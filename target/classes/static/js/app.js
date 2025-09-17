// Custom JavaScript for Tarantula Test Management (Java 11 Compatible)

document.addEventListener('DOMContentLoaded', function() {
    // Initialize tooltips
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Initialize popovers
    var popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    var popoverList = popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });

    // Auto-hide alerts after 5 seconds
    setTimeout(function() {
        var alerts = document.querySelectorAll('.alert');
        alerts.forEach(function(alert) {
            var bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        });
    }, 5000);

    // Confirm delete actions
    var deleteButtons = document.querySelectorAll('[data-confirm-delete]');
    deleteButtons.forEach(function(button) {
        button.addEventListener('click', function(e) {
            var message = this.getAttribute('data-confirm-delete') || 'Are you sure you want to delete this item?';
            if (!confirm(message)) {
                e.preventDefault();
            }
        });
    });

    // Dynamic search
    var searchInputs = document.querySelectorAll('[data-search-target]');
    searchInputs.forEach(function(input) {
        var targetSelector = input.getAttribute('data-search-target');
        var searchTargets = document.querySelectorAll(targetSelector);

        input.addEventListener('input', function() {
            var searchTerm = this.value.toLowerCase();

            searchTargets.forEach(function(target) {
                var text = target.textContent.toLowerCase();
                if (text.includes(searchTerm)) {
                    target.style.display = '';
                } else {
                    target.style.display = 'none';
                }
            });
        });
    });

    // Form validation
    var forms = document.querySelectorAll('.needs-validation');
    Array.prototype.slice.call(forms).forEach(function(form) {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // Loading overlay functions
    function showLoading() {
        var overlay = document.createElement('div');
        overlay.className = 'spinner-overlay';
        overlay.innerHTML = '<div class="spinner-border text-primary" role="status"><span class="visually-hidden">Loading...</span></div>';
        document.body.appendChild(overlay);
    }

    function hideLoading() {
        var overlay = document.querySelector('.spinner-overlay');
        if (overlay) {
            overlay.remove();
        }
    }

    // Show alert function
    function showAlert(title, message, type) {
        var alertContainer = document.querySelector('.alert-container') || document.querySelector('.container-fluid');
        var alertElement = document.createElement('div');
        alertElement.className = 'alert alert-' + type + ' alert-dismissible fade show';
        alertElement.innerHTML = '<strong>' + title + ':</strong> ' + message + 
                                 '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>';
        alertContainer.insertBefore(alertElement, alertContainer.firstChild);

        // Auto-hide after 5 seconds
        setTimeout(function() {
            var bsAlert = new bootstrap.Alert(alertElement);
            bsAlert.close();
        }, 5000);
    }

    // Export functions for global use
    window.TarantulaApp = {
        showLoading: showLoading,
        hideLoading: hideLoading,
        showAlert: showAlert
    };
});

// Utility functions
function formatDate(date) {
    return new Date(date).toLocaleDateString();
}

function formatDateTime(dateTime) {
    return new Date(dateTime).toLocaleString();
}

function escapeHtml(text) {
    var map = {
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#039;'
    };
    return text.replace(/[&<>"']/g, function(m) { return map[m]; });
}