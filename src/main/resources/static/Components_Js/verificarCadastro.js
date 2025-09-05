document.getElementById('validarForm').addEventListener('submit', async function(event) {
    event.preventDefault(); // Impede o envio padrão do formulário
    const codigo = document.getElementById('codigo').value.trim(); // Obtém o valor do campo de código

    if (!codigo) return; // Se o campo estiver vazio, não faz nada

    try {
        const response = await fetch(`http://localhost:8080/verificarCadastro/${encodeURIComponent(codigo)}`, {
            method: 'GET',
            headers: {
                "Accept": "application/json",
                "Content-Type": "application/json"
            }
        });

        if (response.ok) {
            alert("Código validado com sucesso! Você será redirecionado ao login.");
            window.location.href = 'http://localhost:8080/Components_html/login.html'; // Redireciona para login
        }
        
    } catch (error) {
        console.error("Erro ao fazer requisição:", error); // Apenas loga o erro no console
    }
});
