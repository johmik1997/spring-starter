import axios from "axios";
import { get as getFromStore } from "../../localStorage";

const baseurl = import.meta.env.VITE_APP_BASE_URL || "http://127.0.0.1:8000";

export const createRoom = async (forms) => {
  try {
    const user = getFromStore("logged_in_user");

    if (!user?.access_token) {
      throw { detail: "Authentication required" };
    }
    const response = await axios.post(`${baseurl}/api/rooms/`, forms, {
      headers: {
        Authorization: `Bearer ${user.access_token}`,
        "Content-Type": "multipart/form-data",
      },
    });
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};


export const fetchRoomType = async () => {
  try {
    const user = getFromStore("logged_in_user");

    if (!user?.access_token) {
      console.log("not found the access token");

      throw { detail: "Authentication required" };
    }
    const response = await axios.get(`${baseurl}/api/room-types/`, {
      headers: {
        Authorization: `Bearer ${user.access_token}`,
        "Content-Type": "application/json",
      },
    });
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};

export const fetchRoom = async () => {
  try {
    // const user = getFromStore("logged_in_user");

    // if (!user?.access_token) {
    //   console.log("not found the access token");

    //   throw { detail: "Authentication required" };
    // }
    const response = await axios.get(`${baseurl}/api/rooms/`, {
      headers: {
        // Authorization: `Bearer ${user.access_token}`,
        "Content-Type": "application/json",
      },
    });
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};

// api/auth/roomApi.js
export const fetchRoomById = async (roomId) => {
  try {
    const response = await fetch(`${baseurl}/api/rooms/${roomId}/`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        // 'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    });
    
    if (!response.ok) {
      throw new Error('Failed to fetch room details');
    }
    
    const data = await response.json();
    return data;
  } catch (error) {
    console.error('Error fetching room by ID:', error);
    throw error;
  }
};
