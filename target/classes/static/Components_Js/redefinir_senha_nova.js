document.addEventListener("DOMContentLoaded", () => {
  const form = document.getElementById("form-redefinir-senha-nova");
  const novaSenhaInput = document.getElementById("nova-senha-novo");
  const confirmarSenhaInput = document.getElementById("confirmar-senha-novo");

  const toggleNovaSenha = document.getElementById("toggleNovaSenha");
  const toggleConfirmarSenha = document.getElementById("toggleConfirmarSenha");

  // --- Toggle Nova Senha ---
  toggleNovaSenha.addEventListener("click", () => {
    const icone = toggleNovaSenha.querySelector("i");
    novaSenhaInput.type = novaSenhaInput.type === "password" ? "text" : "password";
    icone.classList.toggle("bi-eye-fill");
    icone.classList.toggle("bi-eye-slash-fill");
  });

  // --- Toggle Confirmar Senha ---
  toggleConfirmarSenha.addEventListener("click", () => {
    const icone = toggleConfirmarSenha.querySelector("i");
    confirmarSenhaInput.type = confirmarSenhaInput.type === "password" ? "text" : "password";
    icone.classList.toggle("bi-eye-fill");
    icone.classList.toggle("bi-eye-slash-fill");
  });

  // --- Submit do formulário ---
  const token = new URLSearchParams(window.location.search).get("token");

  form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const novaSenha = novaSenhaInput.value.trim();
    const confirmarSenha = confirmarSenhaInput.value.trim();

    if (!novaSenha || !confirmarSenha) {
      alert("Preencha todos os campos.");
      return;
    }

    if (novaSenha !== confirmarSenha) {
      alert("As senhas não coincidem.");
      return;
    }

    if (!token) {
      alert("Token não encontrado. Verifique o link enviado por e-mail.");
      return;
    }

    try {
      const response = await fetch("http://localhost:8080/usuario/redefinir-senha", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ token, novaSenha }),
      });

      const textoResposta = await response.text();

      if (response.ok) {
        alert(textoResposta);
        window.location.href = "/Components_html/sucesso_no_cadastro.html";
      } else {
        alert("Erro ao redefinir senha: " + textoResposta);
      }
    } catch (error) {
      alert("Erro de conexão. Tente novamente mais tarde.");
    }
  });
});
