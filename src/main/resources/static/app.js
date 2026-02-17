const output = document.getElementById('output');

function usernameBody() {
  return {
    username: document.getElementById('username').value,
    password: document.getElementById('password').value,
  };
}

function emailBody() {
  return {
    email: document.getElementById('email').value,
    password: document.getElementById('emailPassword').value,
  };
}

async function callApi(url, payload, method = 'POST') {
  try {
    const options = { method, headers: { 'Content-Type': 'application/json' } };
    if (method !== 'GET') {
      options.body = JSON.stringify(payload);
    }

    const res = await fetch(url, options);
    const data = await res.json();
    output.textContent = JSON.stringify(data, null, 2);
  } catch (err) {
    output.textContent = 'Error: ' + err.message;
  }
}

document.getElementById('vulnBtn').addEventListener('click', () => callApi('/api/vuln/login', usernameBody()));
document.getElementById('safeBtn').addEventListener('click', () => callApi('/api/safe/login', usernameBody()));
document.getElementById('usersBtn').addEventListener('click', () => callApi('/api/users', null, 'GET'));

document.getElementById('emailClientCheckedBtn').addEventListener('click', () => {
  const emailField = document.getElementById('email');
  if (!emailField.checkValidity()) {
    output.textContent = JSON.stringify({
      success: false,
      message: 'Blocked by browser email validation (client-side only). Use bypass button to demonstrate why this is not enough.'
    }, null, 2);
    return;
  }

  callApi('/api/vuln/email/login', emailBody());
});

document.getElementById('emailBypassClientBtn').addEventListener('click', () => {
  callApi('/api/vuln/email/login', emailBody());
});

document.getElementById('emailWeakValidationBtn').addEventListener('click', () => {
  callApi('/api/vuln/email/login-weak-validation', emailBody());
});

document.getElementById('emailSafeBtn').addEventListener('click', () => {
  callApi('/api/safe/email/login', emailBody());
});
