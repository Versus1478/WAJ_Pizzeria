document.addEventListener('DOMContentLoaded', function () {
	document.querySelectorAll('.password-toggle').forEach(function (button) {
		const input = document.getElementById(button.dataset.target);
		if (!input) {
			return;
		}
		button.addEventListener('click', function () {
			const wasVisible = input.type === 'text';
			input.type = wasVisible ? 'password' : 'text';
			button.setAttribute('aria-label', wasVisible ? 'Zobrazi\u0165 heslo' : 'Skry\u0165 heslo');
			button.setAttribute('aria-pressed', String(!wasVisible));
		});
	});
});
