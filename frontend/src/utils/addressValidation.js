import { validateZipCode } from "./usAddressData.js";

// Address validation functions
export const validateAddress = (addressData) => {
  const errors = {};

  // Address 1 validation
  if (!addressData.address1 || addressData.address1.trim() === "") {
    errors.address1 = "Address 1 is required";
  } else if (addressData.address1.trim().length < 5) {
    errors.address1 = "Address 1 must be at least 5 characters long";
  }

  // State validation
  if (!addressData.state || addressData.state.trim() === "") {
    errors.state = "State is required";
  }

  // City validation
  if (!addressData.city || addressData.city.trim() === "") {
    errors.city = "City is required";
  }

  // ZIP Code validation
  if (!addressData.zipCode || addressData.zipCode.trim() === "") {
    errors.zipCode = "ZIP Code is required";
  } else if (!validateZipCode(addressData.zipCode)) {
    errors.zipCode =
      "Please enter a valid US ZIP code (5 digits or 5+4 format)";
  }

  return errors;
};

// Validate specific address field
export const validateAddressField = (fieldName, value) => {
  switch (fieldName) {
    case "address1":
      if (!value || value.trim() === "") {
        return "Address 1 is required";
      }
      if (value.trim().length < 5) {
        return "Address 1 must be at least 5 characters long";
      }
      return "";

    case "state":
      if (!value || value.trim() === "") {
        return "State is required";
      }
      return "";

    case "city":
      if (!value || value.trim() === "") {
        return "City is required";
      }
      return "";

    case "zipCode":
      if (!value || value.trim() === "") {
        return "ZIP Code is required";
      }
      if (!validateZipCode(value)) {
        return "Please enter a valid US ZIP code (5 digits or 5+4 format)";
      }
      return "";

    default:
      return "";
  }
};
