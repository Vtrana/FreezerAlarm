import axios from 'axios';

export const API_BASE =
    import.meta.env.VITE_API_URL || "http://localhost:8000";

export const API = axios.create({
    baseURL: `${API_BASE}/api`,
    withCredentials: true
});
console.log("API BASE USED:", API.defaults.baseURL);

const redirectToLogin = () => {
    const url = `${API_BASE}/oauth2/authorization/google`;
    console.warn("Unauthorized. Redirecting to login...");
    window.location.href = url;
};

const normErr = (error, fallback = "Unexpected error") => {
    if (error?.response?.status === 401) {
        redirectToLogin();
        return; // stop further handling
    }

    const msg =
        error?.response?.data?.message ||
        (typeof error?.response?.data === "string"
            ? error.response.data
            : null) ||
        error?.message ||
        fallback;

    const e = new Error(msg);
    e.status = error?.response?.status;
    e.data = error?.response?.data;
    return e;
};

export const fetchUsers = async () => {
    try {
        const response = await API.get('/users');
        console.log("Users fetched successfully:", response.data);
        return response.data;
    } catch (error) {
        console.error("Error fetching users:", error.response?.data || error.message);
        throw normErr(error, "Failed to fetch users");
    }
};

// Create a new user
export const createUser = async (userData) => {
    try {
        const response = await API.post('/users', userData);
        console.log("User created successfully:", response.data);
        return response.data;
    } catch (error) {
        console.error("Error creating user:", error.response?.data || error.message);
        throw normErr(error, "Failed to create user");
    }
};

// Update an existing user
export const updateUser = async (id, userData) => {
    try {
        const response = await API.put(`/users/${id}`, userData);
        console.log("User updated successfully:", response.data);
        return response.data;
    } catch (error) {
        console.error("Error updating user:", error.response?.data || error.message);
        throw normErr(error, "Failed to update user");
    }
};

// Delete a user
export const deleteUser = async (id) => {
    try {
        await API.delete(`/users/${id}`);
        return {ok: true};
    } catch (error) {
        console.error("Error deleting user:", error.response?.data || error.message);
        throw normErr(error, "Error deleting user");
    }
};

export const fetchFreezerWithUsers = async (freezerNumber) => {
    try {
        const response = await API.get(
            `/freezers/number/${freezerNumber}/with-users`
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching freezer:", error.response?.data || error.message); // ✅ KEPT

        if (error.response?.status === 404) {
            throw normErr(
                error,
                `Freezer with number ${freezerNumber} does not exist.`
            );
        }

        throw normErr(error, "Error fetching freezer");
    }
};

export const fetchAllFreezersWithUsers = async () => {
    try {
        const response = await API.get("/freezers");
        return response.data;
    } catch (error) {
        console.error("Error fetching freezers:", error.response?.data || error.message);
        throw normErr(error, "Could not fetch freezers");
    }
};

// Fetch the authenticated user's role
export const fetchUserRole = async () => {
    try {
        const response = await API.get("/users/user");
        return response.data?.role || null;
    } catch (error) {
        console.error("Failed to fetch user role:", error.response?.data || error.message);
        return null;
    }
};

export const updateFreezerWithUsers = async (
    id,
    updatedData,
    userIds
) => {
    try {
        const response = await API.put(
            `/freezers/${id}/with-users`,
            {
                id,
                number: updatedData.number,
                address: updatedData.address,
                room: updatedData.room,
                type: updatedData.type,
                file: updatedData.file,
                userIds
            }
        );

        return response.data;
    } catch (error) {
        console.error("Error updating freezer:", error.response?.data || error.message);
        throw normErr(error, "Failed to update freezer");
    }
};

export const deleteFreezer = async (id) => {
    try {
        await API.delete(`/freezers/${id}`);
        return {ok: true};
    } catch (error) {
        console.error("Error deleting freezer:", error.response?.data || error.message);
        throw normErr(error, "Server error while deleting freezer");
    }
};

export const createFreezer = async (freezerData) => {
    const payload = {
        ...freezerData,
        users: freezerData.userIds.map((id) => ({id}))
    };

    try {
        const response = await API.post(
            "/freezers/with-users",
            payload
        );
        return response.data;
    } catch (error) {
        console.error("Error creating freezer:", error.response?.data || error.message); // ✅ KEPT
        throw normErr(error, "Failed to create freezer");
    }
};

export const fetchUserByName = async (username) => {
    try {
        const response = await API.get(
            `/users/by-name/${username}`
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching user by name:", error.response?.data || error.message);
        throw normErr(error, "Failed to fetch user");
    }
};

export const fetchFreezersByUser = async (userId) => {
    try {
        const response = await API.get(
            `/users/${userId}/freezers`
        );
        return response.data;
    } catch (error) {
        console.error("Error fetching freezers by user:", error.response?.data || error.message);
        throw normErr(error, "Error fetching freezers by user");
    }
};

// Delete a freezer from a user

export const deleteFreezerFromUser = async (
    userId,
    freezerId
) => {
    try {
        await API.delete(
            `/freezer-user/users/${userId}/freezers/${freezerId}`
        );
        return {ok: true};
    } catch (error) {
        console.error("Error deleting freezer from user:", error.response?.data || error.message);
        throw normErr(error, "Error deleting freezer from user");
    }
};

export const sendEmail = async (payload) => {
    try {
        const response = await API.post(
            "/email/send",
            payload
        );

        return {
            ok: true,
            status: response.status,
            message: response.data
        };
    } catch (error) {
        console.error("Error sending email:", error.response?.data || error.message); // ✅ KEPT
        throw normErr(error, "Failed to send email");
    }
};