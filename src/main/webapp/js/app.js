document.addEventListener("DOMContentLoaded", () => {
    const baseUrl = window.location.origin + window.location.pathname.replace(/\/$/, "") + "/api/pacientes";
    const baseUrlLabel = document.getElementById("base-url-label");
    if (baseUrlLabel) baseUrlLabel.textContent = baseUrl;

    const statusListado = document.getElementById("status-listado");
    const statusGestion = document.getElementById("status-gestion");
    const statusEstado = document.getElementById("status-estado");
    const tablaBody = document.getElementById("tabla-body");
    const badgeTotal = document.getElementById("badge-total");

    function setStatus(el, msg, ok = true) {
        if (!el) return;
        el.textContent = msg;
        el.className = "status-msg " + (ok ? "ok" : "error");
        if (!msg) el.className = "status-msg";
    }

    // --------- TABS ---------
    document.querySelectorAll(".tab").forEach(tab => {
        tab.addEventListener("click", () => {
            document.querySelectorAll(".tab").forEach(t => t.classList.remove("active"));
            tab.classList.add("active");

            const tabName = tab.getAttribute("data-tab");
            const panelGestion = document.getElementById("panel-gestion");
            const panelEstado = document.getElementById("panel-estado");
            const panelListado = document.getElementById("panel-listado");

            if (panelGestion) panelGestion.style.display = tabName === "gestion" ? "block" : "none";
            if (panelEstado) panelEstado.style.display = tabName === "estado" ? "block" : "none";
            if (panelListado) panelListado.style.display = "block"; // siempre visible
        });
    });

    // --------- LISTAR TODOS ---------
    async function cargarPacientes() {
        setStatus(statusListado, "Cargando pacientes...");
        try {
            const res = await fetch(baseUrl);
            if (!res.ok) throw new Error("Error HTTP " + res.status);
            const data = await res.json();
            if (!tablaBody) return;

            tablaBody.innerHTML = "";
            data.forEach(p => {
                const tr = document.createElement("tr");
                tr.innerHTML = `
                    <td>${p.id}</td>
                    <td>${p.nombre} ${p.apellido}</td>
                    <td>${p.cedula || ""}</td>
                    <td>${p.correo || ""}</td>
                    <td>${p.edad ?? ""}</td>
                    <td>${p.telefono || ""}</td>
                    <td>
                        <span class="chip ${p.activo ? "on" : "off"}">
                            ${p.activo ? "Activo" : "Inactivo"}
                        </span>
                    </td>
                    <td>
                        <button class="btn btn-delete" data-id="${p.id}">Eliminar</button>
                    </td>
                `;
                tablaBody.appendChild(tr);
            });

            if (badgeTotal) {
                badgeTotal.textContent = data.length + (data.length === 1 ? " paciente" : " pacientes");
            }
            setStatus(statusListado, "Listado actualizado", true);
        } catch (e) {
            setStatus(statusListado, "No se pudo cargar el listado", false);
            console.error(e);
        }
    }

    const btnCargar = document.getElementById("btn-cargar");
    if (btnCargar) btnCargar.addEventListener("click", cargarPacientes);

    // --------- BUSCAR POR ID ---------
    const btnBuscarId = document.getElementById("btn-buscar-id");
    if (btnBuscarId) {
        btnBuscarId.addEventListener("click", async () => {
            const inputBuscarId = document.getElementById("buscar-id");
            const id = inputBuscarId ? inputBuscarId.value : "";

            if (!id) {
                setStatus(statusListado, "Ingresa un ID para buscar", false);
                return;
            }

            setStatus(statusListado, "Buscando paciente...");

            try {
                const res = await fetch(`${baseUrl}/${id}`);

                if (res.status === 404) {
                    if (tablaBody) tablaBody.innerHTML = "";
                    if (badgeTotal) badgeTotal.textContent = "0 pacientes";
                    setStatus(statusListado, "Paciente no encontrado", false);
                    return;
                }

                if (!res.ok) throw new Error("Error HTTP " + res.status);
                const p = await res.json();

                if (tablaBody) {
                    tablaBody.innerHTML = "";
                    const tr = document.createElement("tr");
                    tr.innerHTML = `
                        <td>${p.id}</td>
                        <td>${p.nombre} ${p.apellido}</td>
                        <td>${p.cedula || ""}</td>
                        <td>${p.correo || ""}</td>
                        <td>${p.edad ?? ""}</td>
                        <td>${p.telefono || ""}</td>
                        <td>
                            <span class="chip ${p.activo ? "on" : "off"}">
                                ${p.activo ? "Activo" : "Inactivo"}
                            </span>
                        </td>
                    `;
                    tablaBody.appendChild(tr);
                }

                if (badgeTotal) badgeTotal.textContent = "1 paciente";
                setStatus(statusListado, "Paciente encontrado", true);

            } catch (e) {
                setStatus(statusListado, "Error al buscar paciente", false);
                console.error(e);
            }
        });
    }

    // --------- CREAR PACIENTE ---------
    const btnCrear = document.getElementById("btn-crear");
    if (btnCrear) {
        btnCrear.addEventListener("click", async () => {
            const paciente = {
                nombre: document.getElementById("crear-nombre")?.value,
                apellido: document.getElementById("crear-apellido")?.value,
                cedula: document.getElementById("crear-cedula")?.value,
                correo: document.getElementById("crear-correo")?.value,
                direccion: document.getElementById("crear-direccion")?.value,
                telefono: document.getElementById("crear-telefono")?.value,
                edad: document.getElementById("crear-edad")?.value
                    ? parseInt(document.getElementById("crear-edad").value)
                    : null,
                activo: document.getElementById("crear-activo")?.value === "true"
            };

            if (!paciente.nombre || !paciente.apellido) {
                setStatus(statusGestion, "Nombre y apellido son obligatorios", false);
                return;
            }

            setStatus(statusGestion, "Guardando paciente...");

            try {
                const res = await fetch(baseUrl, {
                    method: "POST",
                    headers: {"Content-Type": "application/json"},
                    body: JSON.stringify(paciente)
                });

                if (!res.ok) throw new Error("Error HTTP " + res.status);

                setStatus(statusGestion, "Paciente creado correctamente", true);
                cargarPacientes();

            } catch (e) {
                setStatus(statusGestion, "Error al crear paciente", false);
                console.error(e);
            }
        });
    }

    // --------- ELIMINAR PACIENTE ---------
    document.body.addEventListener("click", async (event) => {
        if (event.target && event.target.classList.contains("btn-delete")) {
            const id = event.target.getAttribute("data-id");

            if (!id) {
                setStatus(statusEstado, "Ingresa un ID", false);
                return;
            }

            if (!confirm(`¿Estás seguro de eliminar al paciente #${id}?`)) return;

            setStatus(statusEstado, "Eliminando...");

            try {
                const res = await fetch(`${baseUrl}/${id}`, {method: "DELETE"});

                if (res.status === 404) {
                    setStatus(statusEstado, "Paciente no encontrado", false);
                    return;
                }

                if (!res.ok) throw new Error("Error HTTP " + res.status);

                const msg = await res.text();
                setStatus(statusEstado, msg || "Paciente eliminado correctamente", true);
                cargarPacientes();

            } catch (e) {
                setStatus(statusEstado, "Error al eliminar", false);
                console.error(e);
            }
        }
    });

    // Cargar listado inicial
    cargarPacientes();
});
