const enrollDevice = async (email, password) => {
    // 1. Standard Login to get Bootstrap JWT
    const loginRes = await fetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
    });
    const { token, userId } = await loginRes.json();

    // 2. Request Certificate P12
    const deviceId = crypto.randomUUID();
    localStorage.setItem('za_device_id', deviceId);

    const certRes = await fetch('/auth/mtls/enroll', {
        method: 'POST',
        headers: {
            'Authorization': `Bearer ${token}`,
            'X-Device-ID': deviceId
        }
    });

    if (certRes.ok) {
        const p12Blob = await certRes.blob();
        const p12Password = certRes.headers.get('X-Cert-Password');

        // In a real app, we'd trigger a download or use WebCrypto (if supported for installation)
        // For this demo, we download the file for the user to install manually.
        const url = window.URL.createObjectURL(p12Blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `zeroauth-${userId}.p12`;
        document.body.appendChild(a);
        a.click();

        alert(`Downloaded Certificate. \nPassword: ${p12Password}\n\nINSTALL THIS IN YOUR BROWSER/OS NOW.`);
        localStorage.setItem('za_jwt', token);
    }
};
window.enrollDevice = enrollDevice;
