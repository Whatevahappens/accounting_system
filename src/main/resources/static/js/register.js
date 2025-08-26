document.getElementById("registerForm").addEventListener("submit", function (e) {
    e.preventDefault();

    const request = {
        firstName: document.getElementById("firstName").value,
        lastName: document.getElementById("lastName").value,
        username: document.getElementById("username").value,
        email: document.getElementById("email").value,
        phone: parseInt(document.getElementById("phone").value),
        password: document.getElementById("password").value,
        birthDate: document.getElementById("birthDate").value
    };

    fetch("http://localhost:8081/register", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(request)
    })
        .then(res => {
            if (!res.ok) throw new Error("Registration failed");
            return res.json();
        })
        .then(data => {
            document.getElementById("message").innerText = "Registered successfully. Go login.";
        })
        .catch(err => {
            document.getElementById("message").innerText = "Registration failed.";
            console.error(err);
        });
});
