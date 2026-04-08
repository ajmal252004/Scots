import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User, Company, ApplicationItem, DashboardData, Page, Round, NotificationItem } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly BASE = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Dashboard
  getDashboard(): Observable<DashboardData> {
    return this.http.get<DashboardData>(`${this.BASE}/dashboard`);
  }

  // Users
  getUsers(params: any = {}): Observable<Page<User>> {
    return this.http.get<Page<User>>(`${this.BASE}/users`, { params: this.toHttpParams(params) });
  }
  createUser(user: any): Observable<User> {
    return this.http.post<User>(`${this.BASE}/users`, user);
  }
  updateUser(id: number, user: any): Observable<User> {
    return this.http.put<User>(`${this.BASE}/users/${id}`, user);
  }
  deleteUser(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/users/${id}`);
  }

  // Companies
  getCompanies(params: any = {}): Observable<Page<Company>> {
    return this.http.get<Page<Company>>(`${this.BASE}/companies`, { params: this.toHttpParams(params) });
  }
  getCompany(id: number): Observable<Company> {
    return this.http.get<Company>(`${this.BASE}/companies/${id}`);
  }
  createCompany(company: any): Observable<Company> {
    return this.http.post<Company>(`${this.BASE}/companies`, company);
  }
  updateCompany(id: number, company: any): Observable<Company> {
    return this.http.put<Company>(`${this.BASE}/companies/${id}`, company);
  }
  deleteCompany(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/companies/${id}`);
  }

  // Rounds
  getRounds(companyId: number): Observable<Round[]> {
    return this.http.get<Round[]>(`${this.BASE}/companies/${companyId}/rounds`);
  }
  addRound(companyId: number, round: any): Observable<Round> {
    return this.http.post<Round>(`${this.BASE}/companies/${companyId}/rounds`, round);
  }

  // Applications
  getApplications(params: any = {}): Observable<Page<ApplicationItem>> {
    return this.http.get<Page<ApplicationItem>>(`${this.BASE}/applications`, { params: this.toHttpParams(params) });
  }
  getApplication(id: number): Observable<ApplicationItem> {
    return this.http.get<ApplicationItem>(`${this.BASE}/applications/${id}`);
  }
  createApplication(data: any): Observable<ApplicationItem> {
    return this.http.post<ApplicationItem>(`${this.BASE}/applications`, data);
  }
  updateApplication(id: number, data: any): Observable<ApplicationItem> {
    return this.http.put<ApplicationItem>(`${this.BASE}/applications/${id}`, data);
  }

  // Notifications
  getNotifications(params: any = {}): Observable<Page<NotificationItem>> {
    return this.http.get<Page<NotificationItem>>(`${this.BASE}/notifications`, { params: this.toHttpParams(params) });
  }
  getUnreadCount(): Observable<{ count: number }> {
    return this.http.get<{ count: number }>(`${this.BASE}/notifications/unread-count`);
  }
  markAllNotificationsRead(): Observable<void> {
    return this.http.post<void>(`${this.BASE}/notifications/mark-all-read`, {});
  }
  markNotificationRead(id: number): Observable<void> {
    return this.http.post<void>(`${this.BASE}/notifications/${id}/mark-read`, {});
  }

  // Departments
  getDepartments(): Observable<string[]> {
    return this.http.get<string[]>(`${this.BASE}/departments`);
  }

  private toHttpParams(params: any): HttpParams {
    let httpParams = new HttpParams();
    Object.keys(params).forEach(key => {
      if (params[key] !== null && params[key] !== undefined && params[key] !== '') {
        httpParams = httpParams.set(key, params[key]);
      }
    });
    return httpParams;
  }
}
