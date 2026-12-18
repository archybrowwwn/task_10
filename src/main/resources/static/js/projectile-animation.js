(() => {
    "use strict";
    const STEP_DURATION_MS = 650;
    const DIRECTIONS = {
        "1": { dx: 0, dy: -1 },
        "2": { dx: 0, dy: 1 },
        "3": { dx: -1, dy: 0 },
        "4": { dx: 1, dy: 0 }
    };

    const wait = (duration) => new Promise((resolve) => window.setTimeout(resolve, duration));

    function getUnitCells(unitId) {
        return Array.from(document.querySelectorAll(".field td.unit[data-unit-id]"))
            .filter((cell) => cell.dataset.unitId === unitId)
            .map((cell) => ({
                element: cell,
                x: Number(cell.dataset.x),
                y: Number(cell.dataset.y)
            }))
            .filter((cell) => Number.isFinite(cell.x) && Number.isFinite(cell.y));
    }

    function getFiringEdge(unitCells, direction) {
        if (unitCells.length === 0) return null;
        let edgeValue;
        if (direction.dx > 0) edgeValue = Math.max(...unitCells.map((cell) => cell.x));
        else if (direction.dx < 0) edgeValue = Math.min(...unitCells.map((cell) => cell.x));
        else if (direction.dy > 0) edgeValue = Math.max(...unitCells.map((cell) => cell.y));
        else edgeValue = Math.min(...unitCells.map((cell) => cell.y));

        const edgeCells = unitCells.filter((cell) =>
            direction.dx !== 0 ? cell.x === edgeValue : cell.y === edgeValue
        );
        const perpendicularValues = edgeCells.map((cell) => direction.dx !== 0 ? cell.y : cell.x);
        const middle = (Math.min(...perpendicularValues) + Math.max(...perpendicularValues)) / 2;
        edgeCells.sort((a, b) =>
            Math.abs((direction.dx !== 0 ? a.y : a.x) - middle) -
            Math.abs((direction.dx !== 0 ? b.y : b.x) - middle)
        );
        return edgeCells[0];
    }

    function buildProjectilePath(form, directionValue) {
        const direction = DIRECTIONS[directionValue];
        const unitId = form.dataset.unitId;
        const attackRange = Math.floor(Number(form.dataset.attackRange));

        if (!direction || !unitId || !Number.isFinite(attackRange) || attackRange <= 1) return [];

        const unitCells = getUnitCells(unitId);
        const origin = getFiringEdge(unitCells, direction);
        if (!origin) return [];

        const boardCells = new Map();
        document.querySelectorAll(".field td[data-x][data-y]").forEach((cell) => {
            boardCells.set(`${cell.dataset.x},${cell.dataset.y}`, cell);
        });

        const path = [];
        for (let step = 1; step < attackRange; step += 1) {
            const x = origin.x + direction.dx * step;
            const y = origin.y + direction.dy * step;
            const cell = boardCells.get(`${x},${y}`);
            if (!cell || cell.classList.contains("unit") || cell.classList.contains("object")) break;
            path.push(cell);
        }

        return path;
    }

    async function animateProjectile(path) {
        for (const cell of path) {
            const projectile = document.createElement("span");
            projectile.className = "projectile-dot";
            projectile.setAttribute("aria-hidden", "true");
            cell.appendChild(projectile);
            await wait(STEP_DURATION_MS);
            projectile.remove();
        }
    }

    function resumeOriginalSubmit(form, submitter) {
        if (!form.isConnected) return;

        form.dataset.projectileResume = "true";
        delete form.dataset.projectileAnimating;

        if (typeof form.requestSubmit === "function") {
            form.requestSubmit(submitter);
            return;
        }
        if (submitter && submitter.name) {
            const directionInput = document.createElement("input");
            directionInput.type = "hidden";
            directionInput.name = submitter.name;
            directionInput.value = submitter.value;
            form.appendChild(directionInput);
        }
        HTMLFormElement.prototype.submit.call(form);
    }

    document.addEventListener("submit", async (event) => {
        const form = event.target;
        if (!(form instanceof HTMLFormElement) || !form.matches("form.unit-fire")) return;
        if (form.dataset.projectileResume === "true") {
            delete form.dataset.projectileResume;
            return;
        }

        const submitter = event.submitter;
        if (!submitter || submitter.name !== "direction") return;
        if (form.dataset.projectileAnimating === "true") {
            event.preventDefault();
            return;
        }

        const path = buildProjectilePath(form, submitter.value);
        if (path.length === 0) return;

        event.preventDefault();
        form.dataset.projectileAnimating = "true";

        try {
            await animateProjectile(path);
        } finally {
            resumeOriginalSubmit(form, submitter);
        }
    });
})();
