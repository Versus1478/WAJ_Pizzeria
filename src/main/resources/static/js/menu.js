document.addEventListener('DOMContentLoaded', function () {
	const header = document.querySelector('.site-header');
	const toggle = header ? header.querySelector('.nav-toggle') : null;
	if (!toggle) {
		return;
	}

	function setOpen(open) {
		header.classList.toggle('is-open', open);
		toggle.setAttribute('aria-expanded', String(open));
		toggle.setAttribute('aria-label', open ? 'Zavrieť menu' : 'Otvoriť menu');
	}

	toggle.addEventListener('click', function () {
		setOpen(!header.classList.contains('is-open'));
	});

	document.addEventListener('click', function (event) {
		if (!header.contains(event.target)) {
			setOpen(false);
		}
	});

	document.addEventListener('keydown', function (event) {
		if (event.key === 'Escape' && header.classList.contains('is-open')) {
			setOpen(false);
			toggle.focus();
		}
	});
});
