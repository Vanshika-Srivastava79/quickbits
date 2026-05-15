const API_BASE_URL = "http://localhost:8080/api";

// simple wrapper around sessionStorage
const storage = {
    set(key, value) {
        sessionStorage.setItem(key, JSON.stringify(value));
    },
    get(key) {
        const raw = sessionStorage.getItem(key);
        return raw ? JSON.parse(raw) : null;
    },
    remove(key) {
        sessionStorage.removeItem(key);
    }
};

// fetch wrapper — handles errors nicely
async function apiFetch(path, options = {}) {
    const response = await fetch(`${API_BASE_URL}${path}`, {
        headers: {
            "Content-Type": "application/json",
            ...(options.headers || {})
        },
        ...options
    });

    const contentType = response.headers.get("content-type") || "";
    const payload = contentType.includes("application/json")
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        const message = (payload && payload.error) || response.statusText || "Something went wrong";
        throw new Error(message);
    }

    return payload;
}
