console.log("payment page loaded");

const token = localStorage.getItem("token");
if (!token) {
    alert("Unauthorized! Please login.");
    window.location.href = "index.html";
}

// INITIATE PAYMENT
function initiatePayment() {
    fetch("http://localhost:8080/api/payment/initiate", {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + token
        },
        body: JSON.stringify({
            amount: document.getElementById("amount").value,
            currency: document.getElementById("currency").value,
            method: document.getElementById("method").value,
            description: document.getElementById("description").value
        })
    })
    .then(res => {
        if (!res.ok) throw new Error("Unauthorized");
        return res.json();
    })
    .then(data => {
        alert("Payment initiated. ID: " + data.id);
        loadHistory();
    })
    .catch(() => alert("Failed to initiate payment"));
}

// COMPLETE PAYMENT
function completePayment(paymentId) {
    fetch(`http://localhost:8080/api/payment/process/${paymentId}`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + token
        }
    })
    .then(res => {
        if (!res.ok) throw new Error("Forbidden");
        return res.json();
    })
    .then(data => {
        alert("Payment completed: " + data.status);
        loadHistory();
    })
    .catch(() => alert("Payment failed"));
}

// LOAD HISTORY
function loadHistory() {
    fetch("http://localhost:8080/api/payment/my", {
        headers: {
            "Content-Type": "application/json",
            "Authorization": "Bearer " + token
        }
    })
    .then(res => {
        if (!res.ok) {
            alert("Unauthorized or session expired");
            return;
        }
        return res.json();
    })
    .then(payments => {
        if (!payments) return;

        const table = document.getElementById("historyTable");
        table.innerHTML = "";

        payments.forEach(p => {
            table.innerHTML += `
                <tr>
                    <td>${p.amount} ${p.currency}</td>
                    <td>${p.description}</td>
                    <td>${p.status}</td>
                    <td>
                        ${p.status === "INITIATED"
                            ? `<button onclick="completePayment(${p.id})">Complete</button>`
                            : "-"}
                    </td>
                </tr>
            `;
        });
    })
    .catch(() => alert("Failed to load history"));
}

// AUTO LOAD
loadHistory();
