document.addEventListener('DOMContentLoaded', function () {
	const live = document.getElementById('order-live');
	if (!live || live.dataset.finished === 'true') {
		return;
	}

	const timer = window.setInterval(function () {
		fetch(window.location.href, { credentials: 'same-origin', headers: { 'X-Requested-With': 'XMLHttpRequest' } })
			.then(function (response) {
				return response.text();
			})
			.then(function (html) {
				const fresh = new DOMParser().parseFromString(html, 'text/html').getElementById('order-live');
				if (!fresh || fresh.dataset.step === live.dataset.step) {
					return;
				}
				live.innerHTML = fresh.innerHTML;
				live.dataset.step = fresh.dataset.step;
				if (fresh.dataset.finished === 'true') {
					window.clearInterval(timer);
				}
			})
			.catch(function () {
				return null;
			});
	}, parseInt(live.dataset.refreshMs, 10));
});
