import api from '../api'

/**
 * Authenticate user with username and password
 * @param {Object} creds
 * @param {string} creds.username
 * @param {string} creds.password
 * @returns {Promise}
 * 
 */
  // const baseurl = import.meta.env.VITE_APP_BASE_URL || 'http://127.0.0.1:8080'



export const createReservation = async (reservationData) => {
  try {
    const response = await api.post('/reservations/', reservationData)
    return response.data
  } catch (error) {
    console.error('Error creating reservation:', error)
    throw error
  }
}


export const getReservations = async () => {
  try {
    const response = await api.get('/reservations/');
    return response.data;
  } catch (err) {
    if (err.response?.data) throw err.response.data;
    throw new Error("Network error");
  }
};

export const getReservationById = async (id) => {
  try {
    const response = await api.get(`/reservations/${id}/`)
    return response.data
  } catch (error) {
    console.error('Error fetching reservation:', error)
    throw error
  }
}

export const updateReservation = async (id, reservationData) => {
  try {
    const response = await api.put(`/reservations/${id}/`, reservationData)
    return response.data
  } catch (error) {
    console.error('Error updating reservation:', error)
    throw error
  }
}

export const deleteReservation = async (id) => {
  try {
    const response = await api.delete(`/reservations/${id}/`)
    return response.data
  } catch (error) {
    console.error('Error deleting reservation:', error)
    throw error
  }
}


export const updateReservationStatus = async (id, status) => {
  const response = await api.patch(`/reservations/${id}/update-status/`, {
    status: status,
  });
  return response.data;
};


// export const createReservation = async (forms) => {
//   try {
//     const user = getFromStore("logged_in_user");

//     if (!user?.access_token) {
//       throw { detail: "Authentication required" };
//     }

//     const response = await axios.post(
//       `${baseurl}/api/reservations/`,
//       forms,
//       {
//         headers: {
//           Authorization: `Bearer ${user.access_token}`,
//           "Content-Type": "application/json",
//         },
//       }
//     );

//     return response.data;
//   } catch (err) {
//     if (err.response?.data) throw err.response.data;
//     throw new Error("Network error");
//   }
// };




