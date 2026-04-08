import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Company, Page } from '../../core/models';

@Component({
  selector: 'app-companies',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ pageTitle }}</h1>
        <p class="page-subtitle">{{ pageSubtitle }}</p>
      </div>
      <button class="btn btn-primary" *ngIf="auth.hasRole('PLACEMENT_OFFICER')" (click)="showModal = true">
        + Add Company
      </button>
    </div>

    <!-- Filters -->
    <div class="glass-card" style="padding: 16px; margin-bottom: 24px">
      <div style="display: flex; gap: 12px; flex-wrap: wrap; align-items: center">
        <input class="form-input" style="flex: 1; min-width: 200px"
               placeholder="🔍 Search companies..."
               [(ngModel)]="search" (input)="onSearch()" />
        <select class="form-select" [(ngModel)]="statusFilter" (change)="loadCompanies()" style="width: 150px">
          <option value="">All Status</option>
          <option value="UPCOMING">Upcoming</option>
          <option value="ONGOING">Ongoing</option>
          <option value="COMPLETED">Completed</option>
        </select>
      </div>
    </div>

    <!-- Cards Grid -->
    <div *ngIf="loading" class="loading-overlay"><div class="loading-spinner"></div></div>

    <div *ngIf="!loading && companies.length > 0" class="grid-3">
      <div *ngFor="let c of companies; let i = index" class="glass-card company-card"
           [style.animation-delay]="(i * 60) + 'ms'" style="animation: slideUp 0.3s ease forwards; opacity: 0">
        <div class="company-card-header">
          <div class="company-logo">🏢</div>
          <span class="badge" [ngClass]="getStatusBadge(c.status)">{{ c.status }}</span>
        </div>
        <h3 class="company-name">{{ c.name }}</h3>
        <p class="company-role">{{ c.roleOffered }}</p>

        <div class="company-details">
          <div class="detail-item">
            <span class="detail-label">Package</span>
            <span class="detail-value">₹{{ c.packageLpa }} LPA</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">Visit Date</span>
            <span class="detail-value">{{ c.visitDate | date:'mediumDate' }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">Rounds</span>
            <span class="detail-value">{{ c.rounds?.length || 0 }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">Applications</span>
            <span class="detail-value">{{ c.totalApplications }}</span>
          </div>
        </div>

        <div class="company-actions">
          <a [routerLink]="['/app/companies', c.id]" class="btn btn-sm btn-secondary" style="flex:1">View Details</a>
          <button class="btn-icon" title="Edit" *ngIf="auth.hasRole('PLACEMENT_OFFICER')" (click)="editCompany(c)">✏️</button>
          <button class="btn-icon" title="Delete" *ngIf="auth.hasRole('PLACEMENT_OFFICER')" (click)="confirmDelete(c)">🗑️</button>
        </div>
      </div>
    </div>

    <div *ngIf="!loading && companies.length === 0" class="empty-state">
      <div class="empty-state-icon">🏢</div>
      <div class="empty-state-text">No companies found</div>
    </div>

    <!-- Pagination -->
    <div class="pagination" *ngIf="totalPages > 1">
      <button (click)="goToPage(page - 1)" [disabled]="page === 0">← Prev</button>
      <button *ngFor="let p of pageNumbers" [class.active]="p === page" (click)="goToPage(p)">{{ p + 1 }}</button>
      <button (click)="goToPage(page + 1)" [disabled]="page >= totalPages - 1">Next →</button>
    </div>

    <!-- Create/Edit Modal -->
    <div class="modal-backdrop" *ngIf="showModal" (click)="closeModal()">
      <div class="modal-content" (click)="$event.stopPropagation()">
        <h2 class="modal-title">{{ editingCompany ? 'Edit Company' : 'Add Company' }}</h2>
        <form (ngSubmit)="saveCompany()" style="display: flex; flex-direction: column; gap: 16px">
          <div class="form-group">
            <label class="form-label">Company Name</label>
            <input class="form-input" [(ngModel)]="form.name" name="name" required placeholder="e.g., Google" />
          </div>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label">Role Offered</label>
              <input class="form-input" [(ngModel)]="form.roleOffered" name="roleOffered" placeholder="e.g., SDE" />
            </div>
            <div class="form-group">
              <label class="form-label">Package (LPA)</label>
              <input class="form-input" [(ngModel)]="form.packageLpa" name="packageLpa" type="number" step="0.1" placeholder="e.g., 12.5" />
            </div>
          </div>
          <div class="grid-2">
            <div class="form-group">
              <label class="form-label">Visit Date</label>
              <input class="form-input" [(ngModel)]="form.visitDate" name="visitDate" type="date" />
            </div>
            <div class="form-group">
              <label class="form-label">Status</label>
              <select class="form-select" [(ngModel)]="form.status" name="status">
                <option value="UPCOMING">Upcoming</option>
                <option value="ONGOING">Ongoing</option>
                <option value="COMPLETED">Completed</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Eligibility Criteria</label>
            <textarea class="form-input" [(ngModel)]="form.eligibilityCriteria" name="eligibilityCriteria"
                      rows="3" placeholder="e.g., CGPA >= 7.0, No backlogs"></textarea>
          </div>
          <div *ngIf="formError" class="form-error" style="padding: 8px; background: rgba(239,68,68,0.1); border-radius: 8px">
            ⚠️ {{ formError }}
          </div>
          <div style="display: flex; gap: 12px; justify-content: flex-end; margin-top: 8px">
            <button type="button" class="btn btn-secondary" (click)="closeModal()">Cancel</button>
            <button type="submit" class="btn" [ngClass]="saved ? 'btn-success' : 'btn-primary'" [disabled]="saving || saved">
              {{ saved ? 'Saved ✓' : (saving ? 'Saving...' : (editingCompany ? 'Update' : 'Create')) }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Delete Confirm -->
    <div class="modal-backdrop" *ngIf="deletingCompany" (click)="deletingCompany = null">
      <div class="modal-content" (click)="$event.stopPropagation()" style="max-width: 400px; text-align: center">
        <h2 class="modal-title">Delete Company</h2>
        <p style="color: var(--text-secondary); margin-bottom: 24px">
          Delete <strong>{{ deletingCompany?.name }}</strong>? All related rounds and applications will be removed.
        </p>
        <div style="display: flex; gap: 12px; justify-content: center">
          <button class="btn btn-secondary" (click)="deletingCompany = null">Cancel</button>
          <button class="btn btn-danger" (click)="deleteCompany()">Delete</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .company-card {
      padding: 24px;
      display: flex;
      flex-direction: column;
      gap: 12px;
    }
    .company-card-header { display: flex; justify-content: space-between; align-items: center; }
    .company-logo {
      width: 44px; height: 44px; border-radius: 12px;
      background: rgba(139,92,246,0.15); display: flex; align-items: center;
      justify-content: center; font-size: 22px;
    }
    .company-name { font-size: 18px; font-weight: 700; }
    .company-role { font-size: 13px; color: var(--text-muted); }
    .company-details {
      display: grid; grid-template-columns: 1fr 1fr; gap: 12px;
      padding: 16px 0; border-top: 1px solid var(--border-color);
      border-bottom: 1px solid var(--border-color);
    }
    .detail-item { display: flex; flex-direction: column; gap: 2px; }
    .detail-label { font-size: 11px; color: var(--text-muted); text-transform: uppercase; letter-spacing: 0.5px; }
    .detail-value { font-size: 14px; font-weight: 600; color: var(--text-primary); }
    .company-actions { display: flex; gap: 8px; align-items: center; }
  `]
})
export class CompaniesComponent implements OnInit {
  companies: Company[] = [];
  page = 0;
  totalPages = 0;
  loading = false;
  search = '';
  statusFilter = '';
  private searchTimeout: any;

  showModal = false;
  editingCompany: Company | null = null;
  deletingCompany: Company | null = null;
  saving = false;
  saved = false;
  formError = '';
  form: any = { status: 'UPCOMING' };

  constructor(public api: ApiService, public auth: AuthService) {}

  get pageTitle(): string {
    if (this.auth.hasRole('STUDENT')) return 'Available Companies';
    if (this.auth.hasRole('PLACEMENT_OFFICER')) return 'Manage Companies';
    return 'Companies';
  }

  get pageSubtitle(): string {
    if (this.auth.hasRole('STUDENT')) return 'Browse companies and apply for placements';
    if (this.auth.hasRole('PLACEMENT_OFFICER')) return 'Add and manage recruiting companies';
    return 'View recruiting companies and their visit schedules';
  }

  ngOnInit() { this.loadCompanies(); }

  loadCompanies() {
    this.loading = true;
    const params: any = { page: this.page, size: 9 };
    if (this.search) params.search = this.search;
    if (this.statusFilter) params.status = this.statusFilter;

    this.api.getCompanies(params).subscribe({
      next: (res) => { this.companies = res.content; this.totalPages = res.totalPages; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  onSearch() {
    clearTimeout(this.searchTimeout);
    this.searchTimeout = setTimeout(() => { this.page = 0; this.loadCompanies(); }, 400);
  }

  goToPage(p: number) { this.page = p; this.loadCompanies(); }
  get pageNumbers(): number[] {
    const pages = [];
    const start = Math.max(0, this.page - 2);
    const end = Math.min(this.totalPages, start + 5);
    for (let i = start; i < end; i++) pages.push(i);
    return pages;
  }

  getStatusBadge(status: string): string {
    const map: any = { UPCOMING: 'badge-applied', ONGOING: 'badge-in-progress', COMPLETED: 'badge-selected' };
    return map[status] || '';
  }

  editCompany(c: Company) {
    this.editingCompany = c;
    this.form = { name: c.name, roleOffered: c.roleOffered, packageLpa: c.packageLpa,
      eligibilityCriteria: c.eligibilityCriteria, visitDate: c.visitDate, status: c.status };
    this.formError = '';
    this.showModal = true;
  }

  closeModal() { this.showModal = false; this.editingCompany = null; this.form = { status: 'UPCOMING' }; this.formError = ''; this.saved = false; }

  saveCompany() {
    this.saving = true;
    this.formError = '';
    const obs = this.editingCompany
      ? this.api.updateCompany(this.editingCompany.id, this.form)
      : this.api.createCompany(this.form);

    obs.subscribe({
      next: () => {
        this.saving = false;
        this.saved = true;
        setTimeout(() => { this.closeModal(); this.loadCompanies(); }, 800);
      },
      error: (err) => { this.saving = false; this.formError = err.error?.message || 'Operation failed'; }
    });
  }

  confirmDelete(c: Company) { this.deletingCompany = c; }

  deleteCompany() {
    if (!this.deletingCompany) return;
    this.api.deleteCompany(this.deletingCompany.id).subscribe({
      next: () => { this.deletingCompany = null; this.loadCompanies(); },
      error: () => { this.deletingCompany = null; }
    });
  }
}
