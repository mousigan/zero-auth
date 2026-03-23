import { collector } from './KeystrokeCollector.js';

export async function agFetch(url, options = {}) {
    const jwt = localStorage.getItem('ag_jwt');
    const deviceId = localStorage.getItem('ag_device_id') || crypto.randomUUID();
    localStorage.setItem('ag_device_id', deviceId);

    const behaviorData = collector.getPackage();
    collector.incrementRequests();

    const headers = {
        ...options.headers,
        'Authorization': `Bearer ${jwt}`,
        'X-Device-ID': deviceId,
        'X-Behavior-Data': btoa(JSON.stringify(behaviorData)),
        'X-Device-Fingerprint': await getFingerprint()
    };

    const response = await fetch(url, { ...options, headers });

    if (response.status === 403 || response.status === 401) {
        const data = await response.json();
        if (data.error === 'CERT_EXPIRED' || data.error === 'mTLS_FAILURE') {
            window.dispatchEvent(new CustomEvent('ag-mtls-required', { detail: data }));
        }
    }

    return response;
}

async function getFingerprint() {
    // Simple mock fingerprint
    return btoa(navigator.userAgent + screen.width + screen.height).substring(0, 32);
}
