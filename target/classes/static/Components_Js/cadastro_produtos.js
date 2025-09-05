document.addEventListener("DOMContentLoaded", async function () {
    const token = localStorage.getItem("token");

    if (!token) {
        redirecionarParaLogin("Acesso negado! Faça login primeiro.");
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/auth/validarToken", {
            method: "GET",
            headers: {
                "Authorization": `Bearer ${token}`,
                "Content-Type": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("Token inválido ou expirado.");
        }

        const texto = await response.text();
        console.log("Token válido:", texto);

        // ✅ Comportamento do ícone de retorno para a home
        const iconeRetorno = document.getElementById("iconeRetornoHome");
        if (iconeRetorno) {
            iconeRetorno.addEventListener("click", function () {
                window.location.href = "/Components_html/home_page.html";
            });
        }

    } catch (error) {
        console.error("Erro de autenticação:", error);
        redirecionarParaLogin("Sessão expirada. Faça login novamente.");
    }

    function redirecionarParaLogin(mensagem) {
        alert(mensagem);
        localStorage.removeItem("token");
        window.location.href = "/Components_html/login.html";
    }
});
