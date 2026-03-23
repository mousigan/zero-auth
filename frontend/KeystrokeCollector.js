class KeystrokeCollector {
    constructor() {
        this.events = [];
        this.lastUpTime = Date.now();
        this.startTime = Date.now();
        this.mouseDistance = 0;
        this.lastMouseX = 0;
        this.lastMouseY = 0;
        this.requestCount = 0;
        this.init();
    }

    init() {
        window.addEventListener('keydown', (e) => this.handleDown(e));
        window.addEventListener('keyup', (e) => this.handleUp(e));
        window.addEventListener('mousemove', (e) => this.handleMouseMove(e));
    }

    handleDown(e) {
        this.currentDown = Date.now();
        this.flightMs = this.currentDown - this.lastUpTime;
    }

    handleUp(e) {
        const upTime = Date.now();
        const dwellMs = upTime - this.currentDown;
        this.events.push({
            key: e.key,
            dwellMs: dwellMs,
            flightMs: this.events.length === 0 ? 0 : this.flightMs
        });
        this.lastUpTime = upTime;
        if (this.events.length > 50) this.events.shift();
    }

    handleMouseMove(e) {
        if (this.lastMouseX !== 0) {
            this.mouseDistance += Math.sqrt(
                Math.pow(e.clientX - this.lastMouseX, 2) + Math.pow(e.clientY - this.lastMouseY, 2)
            );
        }
        this.lastMouseX = e.clientX;
        this.lastMouseY = e.clientY;
    }

    getPackage() {
        const now = Date.now();
        const durationSec = (now - this.startTime) / 1000;
        const pkg = {
            keystrokeSpeed: this.events.length / durationSec,
            mouseSpeed: this.mouseDistance / durationSec,
            sessionDurationMs: now - this.startTime,
            requestsPerMinute: this.requestCount,
            userAgent: navigator.userAgent,
            capturedAt: new Date().toISOString(),
            keystrokeEvents: [...this.events]
        };
        // Reset counters for next window
        this.mouseDistance = 0;
        this.startTime = now;
        this.events = [];
        return pkg;
    }

    incrementRequests() {
        this.requestCount++;
    }
}

export const collector = new KeystrokeCollector();
