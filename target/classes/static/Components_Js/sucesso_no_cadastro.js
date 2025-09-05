// Seleciona o botão
const btnEntrar = document.querySelector('.cadastrar-entrar');

if (btnEntrar) {
  btnEntrar.addEventListener('click', () => {
    // Redireciona para a página de login
    window.location.href = '/login.html'; // Altere para o caminho correto do login
  });
}
