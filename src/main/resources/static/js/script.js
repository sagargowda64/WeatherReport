document.addEventListener('DOMContentLoaded', function() {
    const getLocationBtn = document.getElementById('getLocationBtn');
    
    if (getLocationBtn) {
        getLocationBtn.addEventListener('click', function(e) {
            e.preventDefault();
            
            if (navigator.geolocation) {
                getLocationBtn.textContent = 'Getting location...';
                getLocationBtn.style.pointerEvents = 'none';
                
                navigator.geolocation.getCurrentPosition(
                    function(position) {
                        const lat = position.coords.latitude;
                        const lon = position.coords.longitude;
                        
                        // Redirect to weather endpoint with coordinates
                        window.location.href = `/weather?lat=${lat}&lon=${lon}`;
                    },
                    function(error) {
                        alert('Error getting location: ' + error.message);
                        getLocationBtn.textContent = 'use your current location';
                        getLocationBtn.style.pointerEvents = 'auto';
                    }
                );
            } else {
                alert('Geolocation is not supported by your browser.');
            }
        });
    }
});
