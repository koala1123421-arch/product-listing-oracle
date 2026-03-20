// Debounced search — submits the filter form 500ms after the user stops typing
let searchTimer = null;

function debounceSubmit() {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(function () {
        document.getElementById('filterForm').submit();
    }, 500);
}

// Auto-dismiss flash messages after 4 seconds
document.addEventListener('DOMContentLoaded', function () {
    const flashes = document.querySelectorAll('.flash');
    flashes.forEach(function (el) {
        setTimeout(function () {
            el.style.transition = 'opacity 0.5s';
            el.style.opacity = '0';
            setTimeout(function () { el.remove(); }, 500);
        }, 4000);
    });
});
