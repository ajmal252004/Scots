import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { User, Page } from '../../core/models';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ pageTitle }}</h1>
        <p class="page-subtitle">{{ pageSubtitle }}</p>
      </div>
      <button class="btn btn-primary" (click)="openCreateModal()">+ Create {{ creatableRoleLabel }}</button>
    </div>

    <!-- Filters -->
    <div class="glass-card" style="padding: 16px; margin-bottom: 24px">
      <div style="display: flex; gap: 12px; flex-wrap: wrap; align-items: center">
        <input class="form-input" style="flex: 1; min-width: 200px"
               placeholder="🔍 Search by name, username, or email..."
               [(ngModel)]="search" (input)="onSearch()" />
        <select class="form-select" [(ngModel)]="sortDir" (change)="loadUsers()" style="width: 130px">
          <option value="desc">Newest First</option>
          <option value="asc">Oldest First</option>
        </select>
      </div>
    </div>

    <!-- Users Table -->
    <div class="glass-card" style="overflow: hidden">
      <div *ngIf="loading">
          <table class="data-table">
            <thead>
              <tr>
                <th>{{ creatableRoleLabel }}</th>
                <th>Role</th>
                <th>Department</th>
                <th>Class</th>
                <th>Created</th>
                <th style="width: 100px">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let i of [1,2,3,4,5,6]">
                <td>
                  <div style="display:flex;align-items:center;gap:12px">
                    <div class="skeleton" style="width:36px;height:36px;border-radius:8px"></div>
                    <div>
                      <div class="skeleton skeleton-text" style="width:120px"></div>
                      <div class="skeleton skeleton-text-sm" style="width:160px"></div>
                    </div>
                  </div>
                </td>
                <td><div class="skeleton" style="width:60px;height:22px;border-radius:20px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:50px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:50px"></div></td>
                <td><div class="skeleton skeleton-text" style="width:80px"></div></td>
                <td><div class="skeleton" style="width:60px;height:28px;border-radius:8px"></div></td>
              </tr>
            </tbody>
          </table>
        </div>
      <div *ngIf="!loading && users.length > 0">
        <table class="data-table">
          <thead>
            <tr>
              <th>{{ creatableRoleLabel }}</th>
              <th>Role</th>
              <th>Department</th>
              <th>Class</th>
              <th>Created</th>
              <th style="width: 100px">Actions</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let user of users" class="animate-fade-in">
              <td>
                <div style="display: flex; align-items: center; gap: 12px">
                  <div class="user-avatar-sm">{{ getInitials(user.fullName) }}</div>
                  <div>
                    <div style="font-weight: 600">{{ user.fullName }}</div>
                    <div style="font-size: 12px; color: var(--text-muted)">{{ user.email }}</div>
                  </div>
                </div>
              </td>
              <td><span class="badge badge-role">{{ user.role }}</span></td>
              <td>{{ user.department || '—' }}</td>
              <td>{{ user.className || '—' }}</td>
              <td style="color: var(--text-muted); font-size: 13px">{{ user.createdAt | date:'mediumDate' }}</td>
              <td>
                <div style="display: flex; gap: 6px">
                  <button class="btn-icon" title="Edit" (click)="editUser(user)">✏️</button>
                  <button class="btn-icon" title="Delete" (click)="confirmDelete(user)"
                          *ngIf="auth.hasRole('PRINCIPAL')">🗑️</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div *ngIf="!loading && users.length === 0" class="empty-state">
        <div class="empty-state-icon">👥</div>
        <div class="empty-state-text">No {{ creatableRoleLabel.toLowerCase() }}s found</div>
      </div>
    </div>

    <!-- Pagination -->
    <div class="pagination" *ngIf="totalPages > 1">
      <button (click)="goToPage(page - 1)" [disabled]="page === 0">← Prev</button>
      <button *ngFor="let p of pageNumbers" [class.active]="p === page" (click)="goToPage(p)">{{ p + 1 }}</button>
      <button (click)="goToPage(page + 1)" [disabled]="page >= totalPages - 1">Next →</button>
    </div>

    <!-- Create/Edit Modal -->
    <div class="modal-backdrop" *ngIf="showCreateModal" (click)="closeModal()">
      <div class="modal-content" (click)="$event.stopPropagation()">
        <h2 class="modal-title">{{ editingUser ? 'Edit ' + creatableRoleLabel : 'Create ' + creatableRoleLabel }}</h2>
        <form (ngSubmit)="saveUser()" style="display: flex; flex-direction: column; gap: 16px">
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label">Username</label>
              <input class="form-input" [(ngModel)]="form.username" name="username" required placeholder="username" />
            </div>
            <div class="form-group">
              <label class="form-label">Email</label>
              <input class="form-input" [(ngModel)]="form.email" name="email" required placeholder="user@example.com" type="email" />
            </div>
          </div>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label">Full Name</label>
              <input class="form-input" [(ngModel)]="form.fullName" name="fullName" required placeholder="Full Name" />
            </div>
            <div class="form-group">
              <label class="form-label">Password</label>
              <input class="form-input" [(ngModel)]="form.password" name="password" type="password"
                     [required]="!editingUser" placeholder="Min 6 characters" />
            </div>
          </div>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label">Role</label>
              <select class="form-select" [(ngModel)]="form.role" name="role" required [disabled]="true">
                <option value="">Select Role</option>
                <option value="HOD" *ngIf="auth.hasRole('PRINCIPAL')">HOD</option>
                <option value="FACULTY" *ngIf="auth.hasRole('HOD')">Faculty</option>
                <option value="STUDENT" *ngIf="auth.hasRole('FACULTY')">Student</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">Department</label>
              <!-- PRINCIPAL: full dropdown -->
              <select *ngIf="auth.hasRole('PRINCIPAL')" class="form-select"
                      [(ngModel)]="form.department" name="department" required>
                <option value="">Select Department</option>
                <option *ngFor="let d of departments" [value]="d">{{ d }}</option>
              </select>
              <!-- HOD/FACULTY: locked to own department -->
              <input *ngIf="!auth.hasRole('PRINCIPAL')" class="form-input"
                     [value]="auth.getDepartment()" name="department" disabled />
            </div>
          </div>
          <div class="form-group" *ngIf="form.role === 'STUDENT' || form.role === 'FACULTY'">
            <label class="form-label">Class</label>
            <input class="form-input" [(ngModel)]="form.className" name="className" placeholder="e.g., CSE-A" />
          </div>
          <div *ngIf="formError" class="form-error" style="padding: 8px; background: rgba(239,68,68,0.1); border-radius: 8px">
            ⚠️ {{ formError }}
          </div>
          <div style="display: flex; gap: 12px; justify-content: flex-end; margin-top: 8px">
            <button type="button" class="btn btn-secondary" (click)="closeModal()">Cancel</button>
            <button type="submit" class="btn" [ngClass]="saved ? 'btn-success' : 'btn-primary'" [disabled]="saving || saved">
              {{ saved ? 'Saved ✓' : (saving ? 'Saving...' : (editingUser ? 'Update' : 'Create')) }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Delete Confirm -->
    <div class="modal-backdrop" *ngIf="deletingUser" (click)="deletingUser = null">
      <div class="modal-content" (click)="$event.stopPropagation()" style="max-width: 400px; text-align: center">
        <h2 class="modal-title">Delete {{ creatableRoleLabel }}</h2>
        <p style="color: var(--text-secondary); margin-bottom: 24px">
          Are you sure you want to delete <strong>{{ deletingUser?.fullName }}</strong>? This action cannot be undone.
        </p>
        <div style="display: flex; gap: 12px; justify-content: center">
          <button class="btn btn-secondary" (click)="deletingUser = null">Cancel</button>
          <button class="btn btn-danger" (click)="deleteUser()">Delete</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .user-avatar-sm {
      width: 36px; height: 36px; border-radius: 8px;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-mid));
      display: flex; align-items: center; justify-content: center;
      font-weight: 700; font-size: 12px; color: white; flex-shrink: 0;
    }
  `]
})
export class UsersComponent implements OnInit {
  users: User[] = [];
  page = 0;
  totalPages = 0;
  loading = false;
  search = '';
  roleFilter = '';
  sortDir = 'desc';
  private searchTimeout: any;

  showCreateModal = false;
  editingUser: User | null = null;
  deletingUser: User | null = null;
  saving = false;
  saved = false;
  formError = '';
  form: any = {};
  departments: string[] = [];

  constructor(public api: ApiService, public auth: AuthService) {}

  // ---------- Role-based labels ----------

  get creatableRoleLabel(): string {
    const role = this.auth.getRole();
    if (role === 'PRINCIPAL') return 'HOD';
    if (role === 'HOD') return 'Faculty';
    if (role === 'FACULTY') return 'Student';
    return 'User';
  }

  get pageTitle(): string {
    const role = this.auth.getRole();
    if (role === 'PRINCIPAL') return 'Manage HODs';
    if (role === 'HOD') return 'Manage Faculty';
    if (role === 'FACULTY') return 'Manage Students';
    return 'User Management';
  }

  get pageSubtitle(): string {
    const role = this.auth.getRole();
    if (role === 'PRINCIPAL') return 'Create and manage Head of Department accounts';
    if (role === 'HOD') return 'Create and manage faculty members in your department';
    if (role === 'FACULTY') return 'Create and manage students in your class';
    return 'Manage user accounts';
  }

  ngOnInit() {
    this.loadUsers();
    this.api.getDepartments().subscribe({
      next: (depts) => this.departments = depts,
      error: () => this.departments = ['CSE', 'AI&DS', 'IT', 'AI&ML', 'ECE', 'EEE', 'MECH', 'CSBS']
    });
  }

  loadUsers() {
    this.loading = true;
    const params: any = { page: this.page, size: 10, sortDir: this.sortDir };
    if (this.search) params.search = this.search;
    if (this.roleFilter) params.role = this.roleFilter;

    this.api.getUsers(params).subscribe({
      next: (res) => { this.users = res.content; this.totalPages = res.totalPages; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  onSearch() {
    clearTimeout(this.searchTimeout);
    this.searchTimeout = setTimeout(() => { this.page = 0; this.loadUsers(); }, 400);
  }

  goToPage(p: number) { this.page = p; this.loadUsers(); }

  get pageNumbers(): number[] {
    const pages = [];
    const start = Math.max(0, this.page - 2);
    const end = Math.min(this.totalPages, start + 5);
    for (let i = start; i < end; i++) pages.push(i);
    return pages;
  }

  openCreateModal() {
    this.editingUser = null;
    this.formError = '';
    // Auto-set the role and department
    const role = this.auth.getRole();
    const defaultRole = role === 'PRINCIPAL' ? 'HOD' : role === 'HOD' ? 'FACULTY' : 'STUDENT';
    const dept = this.auth.hasRole('PRINCIPAL') ? '' : this.auth.getDepartment();
    this.form = { role: defaultRole, department: dept, className: '' };
    this.showCreateModal = true;
  }

  editUser(user: User) {
    this.editingUser = user;
    this.form = { ...user, password: '' };
    this.formError = '';
    this.showCreateModal = true;
  }

  closeModal() {
    this.showCreateModal = false;
    this.editingUser = null;
    this.form = {};
    this.formError = '';
    this.saved = false;
  }

  saveUser() {
    this.saving = true;
    this.formError = '';

    // For HOD/FACULTY, force department to their own (backend also enforces)
    if (!this.auth.hasRole('PRINCIPAL')) {
      this.form.department = this.auth.getDepartment();
    }

    const obs = this.editingUser
      ? this.api.updateUser(this.editingUser.id, this.form)
      : this.api.createUser(this.form);

    obs.subscribe({
      next: () => {
        this.saving = false;
        this.saved = true;
        // Show 'Saved ✓' for 800ms then close modal
        setTimeout(() => {
          this.closeModal();
          this.loadUsers();
        }, 800);
      },
      error: (err) => { this.saving = false; this.formError = err.error?.message || 'Operation failed'; }
    });
  }

  confirmDelete(user: User) { this.deletingUser = user; }

  deleteUser() {
    if (!this.deletingUser) return;
    this.api.deleteUser(this.deletingUser.id).subscribe({
      next: () => { this.deletingUser = null; this.loadUsers(); },
      error: () => { this.deletingUser = null; }
    });
  }

  getInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').substring(0, 2).toUpperCase();
  }
}
