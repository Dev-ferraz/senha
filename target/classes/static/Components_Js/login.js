document.addEventListener("DOMContentLoaded", function() {
    // Seleção do formulário e inputs
    const form = document.querySelector("#loginForm");  
    const loginInput = document.querySelector("#login"); 
    const senhaInput = document.querySelector("#senha-login"); // Ajustado para login

    // Evento de submit do formulário
    form.addEventListener("submit", function(event) {
        event.preventDefault();

        const login = loginInput.value;
        const senha = senhaInput.value;

        if (!login || !senha) {
            alert("Por favor, preencha todos os campos.");
            return;
        }

        const loginData = {
            username: login,
            password: senha,
        };

        autenticarUsuario(loginData);
    });

    // Função para autenticar usuário via API
    async function autenticarUsuario(loginData) {
        try {
            const response = await fetch("http://localhost:8080/auth/login", {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(loginData),
            });

            if (!response.ok) {
                const errorData = await response.json();
                throw new Error(errorData.username || 'Credenciais inválidas.');
            }

            const data = await response.json();
            console.log("Usuário autenticado:", data);

            localStorage.setItem("token", data.token);
            alert("Login realizado com sucesso!");
            window.location.href = "/Components_html/home_page.html";

        } catch (error) {
            console.error('Erro na autenticação:', error);
            alert(error.message);
        }
    }

    // ----- Mostrar / Ocultar Senha Login -----
    const toggleSenhaLogin = document.getElementById("toggleSenhaLogin");
    if (toggleSenhaLogin && senhaInput) {
        toggleSenhaLogin.addEventListener("click", function () {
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
