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
			? board.dataset.noticeOne || 'Prišla nová objednávka.'
			: (board.dataset.noticeMany || 'Prišli nové objednávky: ') + added + '.';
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

	updateTitle(knownIds.size);
	window.setInterval(refresh, interval);
});
