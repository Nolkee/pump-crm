const form = document.querySelector('#login-form');
const error = document.querySelector('#login-error');

function showError(message) {
  error.textContent = message;
  error.hidden = false;
}

if (new URLSearchParams(location.search).has('error')) {
  showError('用户名或密码不正确，请重试。');
}

fetch('/api/csrf', { cache: 'no-store' })
  .then(response => {
    if (!response.ok) throw new Error('Session unavailable');
    return response.json();
  })
  .then(csrf => {
    const input = document.querySelector('#login-csrf');
    input.name = csrf.parameter;
    input.value = csrf.token;
    form.querySelector('button').disabled = false;
  })
  .catch(() => showError('无法初始化登录会话，请刷新页面重试。'));
