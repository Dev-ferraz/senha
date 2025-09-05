document.addEventListener("DOMContentLoaded", () => {
  const emailInput = document.getElementById("email-reset");
  const botaoEnviar = document.getElementById("botao-enviar-link");

  if (!emailInput || !botaoEnviar) {
    console.error("Elemento não encontrado.");
    return;
  }

  botaoEnviar.addEventListener("click", async () => {
    const email = emailInput.value.trim();
    if (!email) {
      alert("Por favor, insira seu e-mail.");
      return;
    }

    console.log("Enviando requisição para redefinir senha do email:", email);

    try {
      const response = await fetch("http://localhost:8080/usuario/solicitar-reset-senha", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email }),
      });

      if (response.ok) {
        alert("E-mail de redefinição enviado! Verifique sua caixa de entrada.");
        emailInput.value = "";
      } else {
        const contentType = response.headers.get("content-type");
        if (contentType && contentType.includes("application/json")) {
          const errorData = await response.json();
          alert("Erro: " + (errorData.message || "Não foi possível enviar o e-mail."));
        } else {
          const errorText = await response.text();
          alert("Erro: " + errorText);
        }
      }
    } catch (error) {
      console.error("Erro ao enviar requisição:", error);
      alert("Erro de conexão. Tente novamente mais tarde.");
    }
  });
});
