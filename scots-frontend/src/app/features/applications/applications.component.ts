import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { ApplicationItem } from '../../core/models';

@Component({
  selector: 'app-applications',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="page-header">
      <div>
        <h1 class="page-title">{{ auth.hasRole('STUDENT') ? 'My Applications' : 'Applications' }}</h1>
        <p class="page-subtitle">{{ auth.hasRole('STUDENT') ? 'Track your placement applications' : 'Track all placement applications and their progress' }}</p>
      </div>
    </div>

    <div class="glass-card" style="padding:16px;margin-bottom:24px">
      <div style="display:flex;gap:12px;flex-wrap:wrap;align-items:center">
        <select class="form-select" [(ngModel)]="statusFilter" (change)="onFilterChange()" style="width:160px">
          <option value="">All Status</option>
          <option value="APPLIED">Applied</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="SELECTED">Selected</option>
          <option value="REJECTED">Rejected</option>
        </select>
        <select class="form-select" [(ngModel)]="sortDir" (change)="onFilterChange()" style="width:140px">
          <option value="desc">Newest First</option>
          <option value="asc">Oldest First</option>
        </select>
      </div>
    </div>

    <div *ngIf="loading" class="loading-overlay"><div class="loading-spinner"></div></div>

    <div class="glass-card" style="overflow:hidden" *ngIf="!loading">
      <table class="data-table" *ngIf="apps.length > 0">
        <thead>
          <tr>
            <th>Student</th>
            <th>Company</th>
            <th>Current Round</th>
            <th>Status</th>
            <th>Applied</th>
            <th *ngIf="canUpdate">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let a of apps" class="animate-fade-in">
            <td>
              <div style="font-weight:600">{{ a.studentName }}</div>
              <div style="font-size:12px;color:var(--text-muted)">{{ a.studentDepartment }} · {{ a.studentClassName }}</div>
            </td>
            <td>
              <a [routerLink]="['/app/companies', a.companyId]" style="color:var(--accent-end);text-decoration:none;font-weight:600">
                {{ a.companyName }}
              </a>
            </td>
            <td>{{ a.currentRoundName || '—' }}</td>
            <td><span class="badge" [ngClass]="getClass(a.status)">{{ a.status.replace('_',' ') }}</span></td>
            <td style="color:var(--text-muted);font-size:13px">{{ a.appliedAt | date:'mediumDate' }}</td>
            <td *ngIf="canUpdate">
              <select class="form-select" style="padding:6px 8px;font-size:12px"
                      [ngModel]="a.status" (ngModelChange)="updateStatus(a,$event)">
                <option value="APPLIED">Applied</option>
                <option value="IN_PROGRESS">In Progress</option>
                <option value="SELECTED">Selected</option>
                <option value="REJECTED">Rejected</option>
              </select>
            </td>
          </tr>
        </tbody>
      </table>
      <div *ngIf="apps.length === 0" class="empty-state">
        <div class="empty-state-icon">📋</div>
        <div class="empty-state-text">No applications found</div>
      </div>
    </div>

    <div class="pagination" *ngIf="totalPages > 1">
      <button (click)="goTo(pg-1)" [disabled]="pg===0">← Prev</button>
      <button *ngFor="let p of pageNums" [class.active]="p===pg" (click)="goTo(p)">{{p+1}}</button>
      <button (click)="goTo(pg+1)" [disabled]="pg>=totalPages-1">Next →</button>
    </div>
  `
})
export class ApplicationsComponent implements OnInit {
  apps: ApplicationItem[] = [];
  pg = 0; totalPages = 0; loading = false;
  statusFilter = ''; sortDir = 'desc';

  constructor(public api: ApiService, public auth: AuthService) {}

  get canUpdate() { return this.auth.hasRole('PRINCIPAL','HOD','FACULTY','PLACEMENT_OFFICER'); }

  ngOnInit() { this.load(); }

  onFilterChange() {
    this.pg = 0;
    this.load();
  }

  load() {
    this.loading = true;
    const params: any = { page: this.pg, size: 15, sortDir: this.sortDir };
    if (this.statusFilter) params.status = this.statusFilter;
    if (this.auth.hasRole('STUDENT')) params.studentId = this.auth.getCurrentUser()?.userId;

    this.api.getApplications(params).subscribe({
      next: r => { this.apps = r.content; this.totalPages = r.totalPages; this.loading = false; },
      error: () => this.loading = false
    });
  }

  updateStatus(a: ApplicationItem, s: string) {
    this.api.updateApplication(a.id, { status: s }).subscribe({ next: () => this.load() });
  }

  goTo(p: number) { this.pg = p; this.load(); }
  get pageNums() { const r = []; const s = Math.max(0, this.pg-2); for (let i=s; i<Math.min(this.totalPages,s+5); i++) r.push(i); return r; }
  getClass(s: string) { return {APPLIED:'badge-applied',IN_PROGRESS:'badge-in-progress',SELECTED:'badge-selected',REJECTED:'badge-rejected'}[s]||''; }
}
