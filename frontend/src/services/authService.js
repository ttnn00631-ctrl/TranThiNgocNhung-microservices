const mockUser = {
  id: 1,
  username: "admin",
  fullName: "Quản trị viên",
  role: "Admin",
};

export function getCurrentUser() {
  return mockUser;
}
