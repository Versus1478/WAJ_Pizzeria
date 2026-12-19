document.addEventListener('DOMContentLoaded', function () {
	const board = document.getElementById('order-board');
	if (!board) {
		return;
	}

	const url = board.dataset.refreshUrl;
	const interval = parseInt(board.dataset.refreshMs, 10) || 8000;
	const notice = document.getElementById('board-notice');
	const noticeText = document.getElementById('board-notice-text');
	const noticeClose = document.getElementById('board-notice-close');
	const status = document.getElementById('board-status');
	const statusText = document.getElementById('board-status-text');
	const baseTitle = document.title;

	let knownIds = newOrderIds();
	let filter = 'all';

	function applyFilter() {
		board.querySelectorAll('[data-filter]').forEach(function (button) {
			button.setAttribute('aria-pressed', String(button.dataset.filter === filter));
		});
		board.querySelectorAll('.order-grid [data-group]').forEach(function (item) {
			const isMessage = item.classList.contains('grid-empty');
			if (filter === 'all') {
				item.hidden = isMessage && item.dataset.group !== 'all';
			} else {
				item.hidden = item.dataset.group !== filter;
			}
		});
	}

	board.addEventListener('click', function (event) {
		const button = event.target.closest('[data-filter]');
		if (button) {
			filter = button.dataset.filter;
			applyFilter();
		}
	});

	let busy = false;
	let lastOk = new Date().toLocaleTimeString('sk-SK');

	function newOrderIds() {
		const ids = new Set();
		board.querySelectorAll('[data-group="new"][data-order-id]').forEach(function (card) {
			ids.add(card.dataset.orderId);
		});
		return ids;
	}

	function updateTitle(count) {
		document.title = count > 0 ? '(' + count + ') ' + baseTitle : baseTitle;
	}

	function showNotice(added) {
		noticeText.textContent = added === 1
			? 'Prišla nová objednávka.'
			: 'Prišli nové objednávky: ' + added + '.';
		notice.hidden = false;
	}

	function setStatus(ok) {
		const time = new Date().toLocaleTimeString('sk-SK');
		if (ok) {
			lastOk = time;
		}
		status.classList.toggle('is-offline', !ok);
		statusText.textContent = ok
			? 'Prehľad sa obnovuje automaticky. Naposledy '
			: 'Spojenie so serverom sa prerušilo, skúšam znova. Posledná aktualizácia ';
		const stamp = document.createElement('time');
		stamp.textContent = lastOk;
		statusText.appendChild(stamp);
	}

	function refresh() {
		if (busy || document.hidden) {
			return;
		}
		busy = true;
		fetch(url, { credentials: 'same-origin', headers: { 'X-Requested-With': 'fetch' } })
			.then(function (response) {
				if (response.redirected) {
					window.location.href = response.url;
					return null;
				}
				if (!response.ok) {
					throw new Error('HTTP ' + response.status);
				}
				return response.text();
			})
			.then(function (html) {
				if (html === null) {
					return;
				}
				board.innerHTML = html;
				applyFilter();
				const currentIds = newOrderIds();
				let added = 0;
				currentIds.forEach(function (id) {
					if (!knownIds.has(id)) {
						added += 1;
					}
				});
				if (added > 0) {
					showNotice(added);
				}
				knownIds = currentIds;
				updateTitle(currentIds.size);
				setStatus(true);
			})
			.catch(function () {
				setStatus(false);
			})
			.finally(function () {
				busy = false;
			});
	}

	noticeClose.addEventListener('click', function () {
		notice.hidden = true;
	});

	document.addEventListener('visibilitychange', function () {
		if (!document.hidden) {
			refresh();
		}
	});

	board.classList.add('has-filter');
	applyFilter();
	updateTitle(knownIds.size);
	window.setInterval(refresh, interval);
});
