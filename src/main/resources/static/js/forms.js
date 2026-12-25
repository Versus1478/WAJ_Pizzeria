document.addEventListener('submit', function (event) {
	const form = event.target;
	if (event.defaultPrevented || form.method !== 'post') {
		return;
	}
	if (form.dataset.sent === 'true') {
		event.preventDefault();
		return;
	}
	form.dataset.sent = 'true';
	form.querySelectorAll('button[type="submit"]').forEach(function (button) {
		button.disabled = true;
		if (button.dataset.sendingText) {
			button.dataset.originalText = button.textContent;
			button.textContent = button.dataset.sendingText;
		}
	});
});

document.addEventListener('click', function (event) {
	const button = event.target.closest('[data-fill]');
	if (button) {
		document.getElementById(button.dataset.fill).value = button.dataset.value;
	}
});

window.addEventListener('pageshow', function (event) {
	if (!event.persisted) {
		return;
	}
	document.querySelectorAll('form[data-sent]').forEach(function (form) {
		delete form.dataset.sent;
		form.querySelectorAll('button[type="submit"]').forEach(function (button) {
			button.disabled = false;
			if (button.dataset.originalText) {
				button.textContent = button.dataset.originalText;
			}
		});
	});
});
