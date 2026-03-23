import { agFetch } from './ag-fetch.js';

export async function startMtlsEnrollment() {
    console.log("Starting mTLS enrollment flow...");

    // 1. Call secure enroll endpoint (requires JWT)
    const response = await agFetch('/auth/mtls/enroll', { method: 'POST' });

    if (response.ok) {
        const p12Blob = await response.blob();
        const p12Password = response.headers.get('X-Cert-Password');

        // 2. Trigger download (In a real ZTNA app, this would be handled by a local agent or browser extension)
        const url = window.URL.createObjectURL(p12Blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = 'antigravity-device.p12';
        document.body.appendChild(a);
        a.click();

        alert(`Device certificate issued!\n\n1. Import 'antigravity-device.p12' into your browser/OS.\n2. Use Password: ${p12Password}\n3. Restart browser.`);
        return true;
    } else {
        console.error("Enrollment failed", await response.text());
        return false;
    }
}
