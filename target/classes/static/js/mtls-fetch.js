const mtlsFetch = async (url, options = {}) => {
    const behaviorData = window.collector ? window.collector.packageData() : "";
    const jwt = localStorage.getItem('za_jwt');
    
    const headers = {
        ...options.headers,
        'Authorization': `Bearer ${jwt}`,
        'X-Behavior-Data': behaviorData,
        'X-Device-ID': localStorage.getItem('za_device_id')
    };

    // Note: Browser handles the client certificate automatically 
    // IF it's installed in the OS certificate store.
    const response = await fetch(url, { ...options, headers });
    
    if (response.status === 401 || response.status === 403) {
        const error = await response.json();
        if (error.error === 'STEP_UP_MFA_REQUIRED') {
            window.dispatchEvent(new CustomEvent('za-step-up', { detail: error }));
        }
        if (error.error === 'CERT_EXPIRED') {
            window.location.href = '/enroll.html';
        }
    }
    
    return response;
};
window.mtlsFetch = mtlsFetch;
