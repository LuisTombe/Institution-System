const API_URL = "http://localhost:8080";

function mostrarMensaje(texto, esError = false) {
  const el = document.getElementById("mensaje");
  el.textContent = texto;
  el.className = esError ? "err" : "ok";
  el.style.display = "block";
}

async function leerError(res) {
  try {
    const data = await res.json();
    if (data.detalles) {
      const lista = Object.entries(data.detalles)
        .map(([k, v]) => `${k}: ${v}`)
        .join(", ");
      return `${data.error || "Error"} (${lista})`;
    }
    return data.error || `Error HTTP ${res.status}`;
  } catch {
    return `Error HTTP ${res.status}`;
  }
}

function crearCelda(texto) {
  const td = document.createElement("td");
  td.textContent = texto ?? "";
  return td;
}

function crearBoton(texto, onClick, clase = "secondary") {
  const btn = document.createElement("button");
  btn.type = "button";
  btn.textContent = texto;
  if (clase) btn.className = clase;
  btn.onclick = onClick;
  return btn;
}

// --- HEALTH ---
async function verificarHealth() {
  const el = document.getElementById("healthStatus");
  try {
    const res = await fetch(`${API_URL}/health`);
    if (!res.ok) throw new Error();
    const data = await res.json();
    el.textContent = `${data.status} (${data.service})`;
    el.className = "status-badge status-up";
  } catch {
    el.textContent = "Sin conexión con el servidor";
    el.className = "status-badge status-down";
  }
}

// --- APRENDICES ---
async function cargarAprendices() {
  document.getElementById("buscarTexto").value = "";
  try {
    const res = await fetch(`${API_URL}/api/aprendices`);
    if (!res.ok) return mostrarMensaje(await leerError(res), true);
    renderAprendices(await res.json());
  } catch {
    mostrarMensaje("No se pudo conectar con el backend para listar aprendices.", true);
  }
}

async function buscarAprendices() {
  const texto = document.getElementById("buscarTexto").value.trim();
  try {
    const res = await fetch(`${API_URL}/api/aprendices/buscar?texto=${encodeURIComponent(texto)}`);
    if (!res.ok) return mostrarMensaje(await leerError(res), true);
    const resultados = await res.json();
    renderAprendices(resultados);
    if (texto) {
      mostrarMensaje(`Búsqueda "${texto}": ${resultados.length} resultado(s) encontrado(s).`);
    }
  } catch {
    mostrarMensaje("Error al buscar aprendices.", true);
  }
}

function renderAprendices(lista) {
  const tbody = document.getElementById("tablaAprendices");
  tbody.innerHTML = "";
  if (lista.length === 0) {
    const tr = document.createElement("tr");
    const td = document.createElement("td");
    td.colSpan = 10;
    td.textContent = "Sin registros";
    tr.appendChild(td);
    tbody.appendChild(tr);
    return;
  }
  lista.forEach((a) => {
    const tr = document.createElement("tr");
    tr.append(
      crearCelda(a.id),
      crearCelda(a.documento),
      crearCelda(a.nombres),
      crearCelda(a.apellidos),
      crearCelda(a.correo),
      crearCelda(a.telefono),
      crearCelda(a.fechaNacimiento),
      crearCelda(a.ciudad),
      crearCelda(a.estado)
    );
    const tdAcc = document.createElement("td");
    tdAcc.append(
      crearBoton("Editar", () => editarAprendiz(a), "secondary"),
      document.createTextNode(" "),
      crearBoton("Eliminar", () => eliminarAprendiz(a.id), "danger")
    );
    tr.appendChild(tdAcc);
    tbody.appendChild(tr);
  });
}

function editarAprendiz(a) {
  document.getElementById("aprendizId").value = a.id;
  document.getElementById("aDocumento").value = a.documento;
  document.getElementById("aNombres").value = a.nombres;
  document.getElementById("aApellidos").value = a.apellidos;
  document.getElementById("aCorreo").value = a.correo;
  document.getElementById("aTelefono").value = a.telefono;
  document.getElementById("aFecha").value = a.fechaNacimiento;
  document.getElementById("aCiudad").value = a.ciudad;
  document.getElementById("aEstado").value = a.estado;
  document.getElementById("btnGuardarAprendiz").textContent = "Actualizar Aprendiz";
}

function limpiarFormAprendiz() {
  document.getElementById("formAprendiz").reset();
  document.getElementById("aprendizId").value = "";
  document.getElementById("btnGuardarAprendiz").textContent = "Guardar Aprendiz";
}

async function eliminarAprendiz(id) {
  if (!confirm("¿Eliminar este aprendiz?")) return;
  try {
    const res = await fetch(`${API_URL}/api/aprendices/${id}`, { method: "DELETE" });
    if (!res.ok) return mostrarMensaje(await leerError(res), true);
    mostrarMensaje("Aprendiz eliminado.");
    cargarAprendices();
  } catch {
    mostrarMensaje("Error de conexión al eliminar aprendiz.", true);
  }
}

// --- PROGRAMAS ---
async function cargarProgramas() {
  try {
    const res = await fetch(`${API_URL}/api/programas`);
    if (!res.ok) return mostrarMensaje(await leerError(res), true);
    renderProgramas(await res.json());
  } catch {
    mostrarMensaje("No se pudo conectar con el backend para listar programas.", true);
  }
}

function renderProgramas(lista) {
  const tbody = document.getElementById("tablaProgramas");
  tbody.innerHTML = "";
  if (lista.length === 0) {
    const tr = document.createElement("tr");
    const td = document.createElement("td");
    td.colSpan = 7;
    td.textContent = "Sin registros";
    tr.appendChild(td);
    tbody.appendChild(tr);
    return;
  }
  lista.forEach((p) => {
    const tr = document.createElement("tr");
    tr.append(
      crearCelda(p.id),
      crearCelda(p.nombre),
      crearCelda(p.codigo),
      crearCelda(p.nivel),
      crearCelda(`${p.duracion} meses`),
      crearCelda(p.estado ? "Activo" : "Inactivo")
    );
    const tdAcc = document.createElement("td");
    tdAcc.append(
      crearBoton("Editar", () => editarPrograma(p), "secondary"),
      document.createTextNode(" "),
      crearBoton("Eliminar", () => eliminarPrograma(p.id), "danger")
    );
    tr.appendChild(tdAcc);
    tbody.appendChild(tr);
  });
}

function editarPrograma(p) {
  document.getElementById("programaId").value = p.id;
  document.getElementById("pNombre").value = p.nombre;
  document.getElementById("pCodigo").value = p.codigo;
  document.getElementById("pNivel").value = p.nivel;
  document.getElementById("pDuracion").value = p.duracion;
  document.getElementById("pEstado").value = String(p.estado);
  document.getElementById("btnGuardarPrograma").textContent = "Actualizar Programa";
}

function limpiarFormPrograma() {
  document.getElementById("formPrograma").reset();
  document.getElementById("programaId").value = "";
  document.getElementById("btnGuardarPrograma").textContent = "Guardar Programa";
}

async function eliminarPrograma(id) {
  if (!confirm("¿Eliminar este programa?")) return;
  try {
    const res = await fetch(`${API_URL}/api/programas/${id}`, { method: "DELETE" });
    if (!res.ok) return mostrarMensaje(await leerError(res), true);
    mostrarMensaje("Programa eliminado.");
    cargarProgramas();
  } catch {
    mostrarMensaje("Error de conexión al eliminar programa.", true);
  }
}

window.addEventListener("DOMContentLoaded", () => {
  document.getElementById("buscarTexto").addEventListener("keydown", (e) => {
    if (e.key === "Enter") {
      e.preventDefault();
      buscarAprendices();
    }
  });

  document.getElementById("formAprendiz").addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("aprendizId").value;
    const body = {
      documento: document.getElementById("aDocumento").value.trim(),
      nombres: document.getElementById("aNombres").value.trim(),
      apellidos: document.getElementById("aApellidos").value.trim(),
      correo: document.getElementById("aCorreo").value.trim(),
      telefono: document.getElementById("aTelefono").value.trim(),
      fechaNacimiento: document.getElementById("aFecha").value,
      ciudad: document.getElementById("aCiudad").value.trim(),
      estado: document.getElementById("aEstado").value
    };
    try {
      const res = await fetch(
        id ? `${API_URL}/api/aprendices/${id}` : `${API_URL}/api/aprendices`,
        {
          method: id ? "PUT" : "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(body)
        }
      );
      if (!res.ok) return mostrarMensaje(await leerError(res), true);
      mostrarMensaje(id ? "Aprendiz actualizado." : "Aprendiz creado.");
      limpiarFormAprendiz();
      cargarAprendices();
    } catch {
      mostrarMensaje("Error de conexión al guardar aprendiz.", true);
    }
  });

  document.getElementById("formPrograma").addEventListener("submit", async (e) => {
    e.preventDefault();
    const id = document.getElementById("programaId").value;
    const body = {
      nombre: document.getElementById("pNombre").value.trim(),
      codigo: document.getElementById("pCodigo").value.trim(),
      nivel: document.getElementById("pNivel").value,
      duracion: Number(document.getElementById("pDuracion").value),
      estado: document.getElementById("pEstado").value === "true"
    };
    try {
      const res = await fetch(
        id ? `${API_URL}/api/programas/${id}` : `${API_URL}/api/programas`,
        {
          method: id ? "PUT" : "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(body)
        }
      );
      if (!res.ok) return mostrarMensaje(await leerError(res), true);
      mostrarMensaje(id ? "Programa actualizado." : "Programa creado.");
      limpiarFormPrograma();
      cargarProgramas();
    } catch {
      mostrarMensaje("Error de conexión al guardar programa.", true);
    }
  });

  verificarHealth();
  cargarAprendices();
  cargarProgramas();
});
