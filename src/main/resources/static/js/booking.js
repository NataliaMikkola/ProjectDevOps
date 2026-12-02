// Live price estimate on the booking form.
// The server still checks everything; this only helps the guest see the total before booking.
(function () {
    const form = document.getElementById('booking-form');
    if (!form) return;

    const pricePerNight = Number(form.dataset.price);
    const checkIn = document.getElementById('checkIn');
    const checkOut = document.getElementById('checkOut');
    const estimate = document.getElementById('estimate');
    const DAY_MS = 24 * 60 * 60 * 1000;

    function addDays(isoDate, days) {
        const d = new Date(isoDate + 'T00:00:00Z');
        d.setUTCDate(d.getUTCDate() + days);
        return d.toISOString().slice(0, 10);
    }

    function update() {
        // Check-out can't be earlier than the day after check-in
        if (checkIn.value) {
            checkOut.min = addDays(checkIn.value, 1);
        }

        if (!checkIn.value || !checkOut.value) {
            estimate.textContent = 'Choose your dates to see the total.';
            estimate.classList.remove('is-ready', 'is-problem');
            return;
        }

        const nights = Math.round(
            (Date.parse(checkOut.value + 'T00:00:00Z') - Date.parse(checkIn.value + 'T00:00:00Z')) / DAY_MS
        );

        if (nights < 1) {
            estimate.textContent = 'Check-out must be at least one day after check-in.';
            estimate.classList.add('is-problem');
            estimate.classList.remove('is-ready');
            return;
        }

        const total = nights * pricePerNight;
        estimate.textContent = nights + (nights === 1 ? ' night' : ' nights') +
            ' × €' + pricePerNight + ' = €' + total;
        estimate.classList.add('is-ready');
        estimate.classList.remove('is-problem');
    }

    checkIn.addEventListener('change', update);
    checkOut.addEventListener('change', update);
    update();
})();
