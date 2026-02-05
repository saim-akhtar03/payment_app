
alert("JS LOADED");

const BASE_URL = "http://localhost:8080/api/auth";

function showMessage(msg, error = false) {
    const message = document.getElementById("message");
    message.style.color = error ? "red" : "green";
    message.innerText = msg;
}

// REGISTER
function register() {
    fetch(`${BASE_URL}/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            username: document.getElementById("reg-username").value,
            password: document.getElementById("reg-password").value,
            email: document.getElementById("reg-email").value
        })
    })
    .then(res => res.text())
    .then(data => showMessage(data));
}

// VERIFY OTP
function verifyOtp() {
    fetch(`${BASE_URL}/verify`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            email: document.getElementById("verify-email").value,
            otp: document.getElementById("verify-otp").value
        })
    })
    .then(res => res.text())
    .then(data => showMessage(data));
}

// LOGIN
function login() {
    fetch(`${BASE_URL}/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
            username: document.getElementById("login-username").value,
            password: document.getElementById("login-password").value
        })
    })
    .then(res => res.json())
    .then(data => {
         localStorage.setItem("token", data.token);
         window.location.href = "payment.html";
     })
    .catch(() => showMessage("Login failed", true));
}
