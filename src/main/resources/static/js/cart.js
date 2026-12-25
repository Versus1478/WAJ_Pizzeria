document.addEventListener('DOMContentLoaded', function () {
	const track = document.getElementById('box-track');
	if (!track) {
		return;
	}

	function boxWidth() {
		return track.firstElementChild.offsetWidth;
	}

	function showBox(index) {
		track.scrollTo({ left: index * boxWidth() });
	}

	document.querySelectorAll('.box-arrow').forEach(function (arrow) {
		arrow.addEventListener('click', function () {
			const count = track.children.length;
			const current = Math.round(track.scrollLeft / boxWidth());
			showBox((current + Number(arrow.dataset.step) + count) % count);
		});
	});

	function updateCart(page) {
		['.cart-main', '.cart-sum', '.cart-box'].forEach(function (part) {
			document.querySelector(part).innerHTML = page.querySelector(part).innerHTML;
		});
		page.querySelectorAll('.box > img').forEach(function (image, index) {
			track.children[index].querySelector('img').src = image.src;
		});
	}

	document.addEventListener('submit', function (event) {
		const form = event.target;
		if (!form.matches('.stepper form')) {
			return;
		}
		event.preventDefault();
		const buttonId = event.submitter.id;

		fetch(form.action, { method: 'POST', body: new URLSearchParams(new FormData(form)) })
			.then(function (response) {
				return response.text();
			})
			.then(function (html) {
				updateCart(new DOMParser().parseFromString(html, 'text/html'));
				document.getElementById(buttonId).focus();
				showBox(form.dataset.box);
			})
			.catch(function () {
				window.location.reload();
			});
	});
});
