document.addEventListener("DOMContentLoaded", () => {
  // ----- Código para cadastro -----
  const formCadastro = document.querySelector("form.cadastro-form");
  if (formCadastro) {
    formCadastro.addEventListener("submit", function(event) {
      event.preventDefault();

      const nomeInput = document.querySelector("input[name='nome']");
      const loginInput = document.querySelector("input[name='login']");
      const senhaInput = document.querySelector("input[name='senha']");
      const emailInput = document.querySelector("input[name='email']");

      if (!nomeInput || !loginInput || !senhaInput || !emailInput) {
        console.error("Um ou mais campos de input não foram encontrados!");
        alert("Erro interno: Campos do formulário não encontrados. Atualize a página e tente novamente.");
        return;
      }

      const formData = {
        nome: nomeInput.value,
        login: loginInput.value,
        senha: senhaInput.value,
        email: emailInput.value,
      };

      async function cadastra(formData) {
        try {
          const response = await fetch("http://localhost:8080/usuario", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(formData),
          });

          if (!response.ok) {
            throw new Error(`Erro na requisição: ${response.status} - ${response.statusText}`);
          }

          const contentType = response.headers.get("content-type");
          if (contentType && contentType.includes("application/json")) {
            return await response.json();
          } else {
            return await response.text();
          }
        } catch (error) {
          console.error("Erro ao realizar a requisição:", error);
          throw error;
        }
      }

      cadastra(formData)
        .then((response) => {
          console.log("Cadastro realizado com sucesso:", response);
          alert("Cadastro realizado com sucesso! Você será redirecionado para a verificação de código.");
          setTimeout(() => {
            window.location.href = "http://localhost:8080/Components_html/verificarCadastro.html";
          }, 2000);
        })
        .catch((error) => {
          console.error("Erro ao realizar o cadastro:", error);
          alert("Erro ao realizar o cadastro. Tente novamente.");
        });
    });
  }

  // ----- Código para reset de senha -----
  const emailInputReset = document.getElementById("email-reset");
  const botaoEnviarReset = document.getElementById("botao-enviar-link");

  if (emailInputReset && botaoEnviarReset) {
    botaoEnviarReset.addEventListener("click", async () => {
      const email = emailInputReset.value.trim();
      if (!email) {
        alert("Por favor, insira seu e-mail.");
        return;
      }

      try {
        const response = await fetch("http://localhost:8080/usuario/solicitar-reset-senha", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ email }),
        });

        if (response.ok) {
          alert("E-mail de redefinição enviado! Verifique sua caixa de entrada.");
          emailInputReset.value = ""; // limpa o campo após sucesso
          console.log("Requisição enviada com sucesso.");
        } else {
          const contentType = response.headers.get("content-type");
          if (contentType && contentType.includes("application/json")) {
            const errorData = await response.json();
            alert("Erro: " + (errorData.message || "Não foi possível enviar o e-mail."));
          } else {
            const errorText = await response.text();
            alert("Erro: " + errorText);
          }
          console.warn("Resposta do servidor com erro:", response.status, response.statusText);
        }
      } catch (error) {
        console.error("Erro ao enviar requisição:", error);
        alert("Erro de conexão. Tente novamente mais tarde.");
      }
    });
  }

  
  // ----- Mostrar / Ocultar Senha -----
 const toggleSenha = document.getElementById("toggleSenha");
const senhaInput = document.getElementById("senha");

if (toggleSenha && senhaInput) {
  toggleSenha.addEventListener("click", function () {
    const icone = this.querySelector("i"); // pega o <i> dentro do span

    if (senhaInput.type === "password") {
      senhaInput.type = "text";
      icone.classList.remove("bi-eye-fill");       // remove olho aberto
      icone.classList.add("bi-eye-slash-fill");    // adiciona olho fechado
    } else {
      senhaInput.type = "password";
      icone.classList.remove("bi-eye-slash-fill"); // remove olho fechado
      icone.classList.add("bi-eye-fill");          // adiciona olho aberto
    }
  });
}






});
