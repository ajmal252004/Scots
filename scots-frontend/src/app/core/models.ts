export interface User {
  id: number;
  username: string;
  email: string;
  fullName: string;
  role: 'PRINCIPAL' | 'HOD' | 'FACULTY' | 'STUDENT' | 'PLACEMENT_OFFICER';
  department: string;
  className: string;
  createdAt: string;
}

export interface Company {
  id: number;
  name: string;
  roleOffered: string;
  packageLpa: number;
  eligibilityCriteria: string;
  visitDate: string;
  status: 'UPCOMING' | 'ONGOING' | 'COMPLETED';
  rounds: Round[];
  totalApplications: number;
  createdAt: string;
}

export interface Round {
  id: number;
  roundName: string;
  roundOrder: number;
  description: string;
  scheduledAt: string;
}

export interface ApplicationItem {
  id: number;
  studentId: number;
  studentName: string;
  studentDepartment: string;
  studentClassName: string;
  companyId: number;
  companyName: string;
  status: 'APPLIED' | 'IN_PROGRESS' | 'SELECTED' | 'REJECTED';
  currentRoundName: string;
  rounds: ApplicationRound[];
  appliedAt: string;
}

export interface ApplicationRound {
  id: number;
  roundId: number;
  roundName: string;
  roundOrder: number;
  result: 'PENDING' | 'PASSED' | 'FAILED';
  remarks: string;
  evaluatedAt: string;
}

export interface DashboardData {
  totalStudents: number;
  totalCompanies: number;
  totalApplications: number;
  totalPlacements: number;
  placementPercentage: number;
  departmentWisePlacements: { [key: string]: number };
  departmentWiseStudents: { [key: string]: number };
  topCompanies: CompanyStat[];
  statusBreakdown: { [key: string]: number };
  recentApplications: ApplicationItem[];
  highestPackageOverall: number | null;
  highestPackageByDepartment: { [key: string]: number };
  highestPackageInScope: number | null;
}

export interface CompanyStat {
  companyName: string;
  totalApplications: number;
  selected: number;
  packageLpa: number;
}

export interface NotificationItem {
  id: number;
  message: string;
  type: string;
  read: boolean;
  createdAt: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  username: string;
  fullName: string;
  role: string;
  userId: number;
  department: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}
