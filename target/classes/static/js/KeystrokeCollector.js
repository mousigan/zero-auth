class KeystrokeCollector {
    constructor(userId) {
        this.userId = userId;
        this.events = [];
        this.startTime = Date.now();
        this.lastEventTime = 0;
        this.mouseDistance = 0;
        this.requestCount = 0;
        this.init();
    }

    init() {
        document.addEventListener('keydown', (e) => this.handleKeyDown(e));
        document.addEventListener('keyup', (e) => this.handleKeyUp(e));
        document.addEventListener('mousemove', (e) => this.handleMouseMove(e));
        setInterval(() => this.requestCount++, 60000); // dummy req counter
    }

    handleKeyDown(e) {
        this.keyDownTime = Date.now();
    }

    handleKeyUp(e) {
        const now = Date.now();
        const dwellMs = now - this.keyDownTime;
        const flightMs = this.lastEventTime ? (this.keyDownTime - this.lastEventTime) : 0;
        this.lastEventTime = now;

        this.events.push({
            key: e.key,
            dwellMs: dwellMs,
            flightMs: flightMs
        });

        if (this.events.length > 50) this.events.shift();
    }

    handleMouseMove(e) {
        // simple distance calculation
        this.mouseDistance += Math.sqrt(Math.pow(e.movementX, 2) + Math.pow(e.movementY, 2));
    }

    packageData() {
        const duration = Date.now() - this.startTime;
        const data = {
            userId: this.userId,
            keystrokeSpeed: (this.events.length / (duration / 1000)).toFixed(2),
            mouseSpeed: (this.mouseDistance / (duration / 1000)).toFixed(2),
            sessionDurationMs: duration,
            requestsPerMinute: this.requestCount,
            ipAddress: "127.0.0.1", // Mock: Server usually detects real IP
            userAgent: navigator.userAgent,
            deviceId: localStorage.getItem('ag_device_id') || 'unknown',
            capturedAt: new Date().toISOString(),
            keystrokeEvents: this.events
        };
        // return base64 for header
        return btoa(JSON.stringify(data));
    }
}
window.KeystrokeCollector = KeystrokeCollector;
