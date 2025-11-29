import axios from "axios";
import { get as getFromStore } from "../../localStorage";

const baseurl =
  import.meta.env.VITE_APP_BASE_URL || "http://127.0.0.1:8000";

/**
 * LOGIN
 */
export const authenticate = async (creds) => {
  try {
    const response = await axios.post(
      `${baseurl}/api/accounts/login/`,
      creds,
      { headers: { "Content-Type": "application/json" } }
    );
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};

/**
 * CUSTOMER SIGNUP (public)
 */
export const register = async (forms) => {
  try {
    const response = await axios.post(
      `${baseurl}/api/accounts/signup/`,
      forms,
      { headers: { "Content-Type": "application/json" } }
    );
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};

export const registerUser = async (forms) => {
  try {
    const user = getFromStore("logged_in_user");

    if (!user?.access_token) {
      throw { detail: "Authentication required" };
    }

    const response = await axios.post(
      `${baseurl}/api/accounts/users/`,
      forms,
      {
        headers: {
          Authorization: `Bearer ${user.access_token}`,
          "Content-Type": "application/json",
        },
      }
    );

    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};


export const fetchCustomers = async () => {
  try {
    const stored = localStorage.getItem("logged_in_user");
    const user = stored ? JSON.parse(stored) : null;

    if (!user?.access_token) {
      console.log("not found the access token");
      throw { detail: "Authentication required" };
    }

    const response = await axios.get(
      `${baseurl}/api/accounts/list/?role=customer`,
      {
        headers: {
          Authorization: `Bearer ${user.access_token}`,
          "Content-Type": "application/json",
        },
      }
    );

    return response.data;

  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};
