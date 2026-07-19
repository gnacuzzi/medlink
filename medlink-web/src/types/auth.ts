export interface TokenResponse {
  accessToken: string;
  refreshToken?: string;
  tokenType: string;
  expiresIn?: number;
}

export interface CurrentUserLinks {
  self: string;
  resource?: string;
}

export interface CurrentUser {
  id: string;
  role: "PATIENT" | "MEDIC" | string;
  firstName: string;
  lastName: string;
  email: string;
  links: CurrentUserLinks;
}
