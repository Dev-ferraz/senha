// ✅ Botão Administrativo
document.addEventListener("DOMContentLoaded", function () {
    const btnAdministrativo = document.getElementById("btnAdministrativo");

    if (btnAdministrativo) {
        btnAdministrativo.addEventListener("click", function () {
            const senha = prompt("Digite a senha para acessar o Administrativo:");

            // Verifica se a senha está correta
            if (senha === "admin123") {
                // Senha correta, redireciona para a página administrativa
                window.location.href = "http://localhost:8080/Components_html/administracao.html";
            } else if (senha === null || senha === "") {
                // Caso o usuário cancele o prompt ou deixe vazio
                alert("Você cancelou ou não digitou a senha. Acesso negado.");
            } else {
                // Senha incorreta, não redireciona e exibe alerta
                alert("Senha incorreta! Acesso negado.");
            }
        });
    }
});
