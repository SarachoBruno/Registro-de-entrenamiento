const API_URL = "http://localhost:8080"; // tu backend

// Registro
document.getElementById("registerForm").addEventListener("submit", async (e) => {
  e.preventDefault();

  const user = {
    username: document.getElementById("regUsername").value,
    email: document.getElementById("regEmail").value,
    password: document.getElementById("regPassword").value
  };

  try {
    const res = await fetch(`${API_URL}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(user)
    });

    if (res.ok) {
      document.getElementById("registerMsg").innerText = "✅ Usuario registrado";
    } else {
      const err = await res.text();
      document.getElementById("registerMsg").innerText = "❌ " + err;
    }
  } catch (error) {
    document.getElementById("registerMsg").innerText = "❌ Error de conexión";
  }
});

// Login
document.getElementById("loginForm").addEventListener("submit", async (e) => {
  e.preventDefault();

  const credentials = {
    username: document.getElementById("loginUsername").value,
    password: document.getElementById("loginPassword").value
  };

  try {
    const res = await fetch(`${API_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(credentials)
    });

    if (res.ok) {
      const data = await res.json();
      localStorage.setItem("token", data.token); // Guardamos el JWT
      document.getElementById("loginMsg").innerText = "✅ Login exitoso";
    } else {
      const err = await res.text();
      document.getElementById("loginMsg").innerText = "❌ " + err;
    }
  } catch (error) {
    document.getElementById("loginMsg").innerText = "❌ Error de conexión";
  }
});

// Probar endpoint protegido
document.getElementById("btnProtected").addEventListener("click", async () => {
  const token = localStorage.getItem("token");

  if (!token) {
    document.getElementById("protectedMsg").innerText = "⚠️ No hay token. Logueate primero.";
    return;
  }

  try {
    const res = await fetch(`${API_URL}/api/me`, {
  method: "GET",
  headers: {
    "Authorization": "Bearer " + token
  }
});

    if (res.ok) {
      const data = await res.json();
      document.getElementById("protectedMsg").innerText = JSON.stringify(data, null, 2);
    } else {
      document.getElementById("protectedMsg").innerText = "❌ Acceso denegado";
    }
  } catch (error) {
    document.getElementById("protectedMsg").innerText = "❌ Error de conexión";
  }
});
