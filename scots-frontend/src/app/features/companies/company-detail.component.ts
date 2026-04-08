import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { Company, ApplicationItem } from '../../core/models';

@Component({
  selector: 'app-company-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div *ngIf="company; else loadingTpl">
      <div class="page-header">
        <div>
          <a routerLink="/app/companies" style="color:var(--text-muted);text-decoration:none;font-size:13px">← Back</a>
          <h1 class="page-title" style="margin-top:8px">{{ company.name }}</h1>
          <p class="page-subtitle">{{ company.roleOffered }} · ₹{{ company.packageLpa }} LPA</p>
        </div>
        <div style="display:flex;gap:8px;align-items:center">
          <span class="badge" [ngClass]="getStatusBadge(company.status)">{{ company.status }}</span>
          <button class="btn btn-primary btn-sm" *ngIf="auth.hasRole('STUDENT')" (click)="applyToCompany()" [disabled]="applied">
            {{ applied ? '✓ Applied' : 'Apply Now' }}
          </button>
        </div>
      </div>
      <div class="grid-2" style="margin-bottom:24px">
        <div class="glass-card" style="padding:24px">
          <h3 style="font-size:16px;font-weight:700;margin-bottom:16px">Details</h3>
          <div class="info-row"><span class="il">Visit Date</span><span class="iv">{{ company.visitDate | date:'fullDate' }}</span></div>
          <div class="info-row"><span class="il">Eligibility</span><span class="iv">{{ company.eligibilityCriteria || 'Open' }}</span></div>
          <div class="info-row"><span class="il">Applications</span><span class="iv">{{ company.totalApplications }}</span></div>
        </div>
        <div class="glass-card" style="padding:24px">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
            <h3 style="font-size:16px;font-weight:700">Rounds</h3>
            <button class="btn btn-sm btn-secondary" *ngIf="auth.hasRole('PLACEMENT_OFFICER')" (click)="showRoundModal=true">+ Add</button>
          </div>
          <div *ngFor="let r of company.rounds" style="padding:10px 0;border-bottom:1px solid var(--border-color)">
            <div style="font-weight:600">{{ r.roundOrder }}. {{ r.roundName }}</div>
            <div style="font-size:12px;color:var(--text-muted)">{{ r.description }}</div>
          </div>
          <div *ngIf="company.rounds.length===0" class="empty-state" style="padding:16px"><div class="empty-state-text">No rounds yet</div></div>
        </div>
      </div>
      <div class="glass-card" style="padding:24px">
        <h3 style="font-size:16px;font-weight:700;margin-bottom:16px">Applications</h3>
        <table class="data-table" *ngIf="applications.length>0">
          <thead><tr><th>Student</th><th>Dept</th><th>Status</th><th>Applied</th>
            <th *ngIf="auth.hasRole('PRINCIPAL','HOD','FACULTY','PLACEMENT_OFFICER')">Update</th></tr></thead>
          <tbody>
            <tr *ngFor="let a of applications">
              <td style="font-weight:600">{{ a.studentName }}</td>
              <td>{{ a.studentDepartment }}</td>
              <td><span class="badge" [ngClass]="getAppStatus(a.status)">{{ a.status.replace('_',' ') }}</span></td>
              <td style="color:var(--text-muted);font-size:13px">{{ a.appliedAt | date:'mediumDate' }}</td>
              <td *ngIf="auth.hasRole('PRINCIPAL','HOD','FACULTY','PLACEMENT_OFFICER')">
                <select class="form-select" style="padding:6px 8px;font-size:12px" [ngModel]="a.status" (ngModelChange)="updateStatus(a,$event)">
                  <option value="APPLIED">Applied</option><option value="IN_PROGRESS">In Progress</option>
                  <option value="SELECTED">Selected</option><option value="REJECTED">Rejected</option>
                </select>
              </td>
            </tr>
          </tbody>
        </table>
        <div *ngIf="applications.length===0" class="empty-state" style="padding:24px"><div class="empty-state-text">No applications</div></div>
      </div>
    </div>
    <div class="modal-backdrop" *ngIf="showRoundModal" (click)="showRoundModal=false">
      <div class="modal-content" (click)="$event.stopPropagation()">
        <h2 class="modal-title">Add Round</h2>
        <form (ngSubmit)="saveRound()" style="display:flex;flex-direction:column;gap:16px">
          <div class="grid-2">
            <div class="form-group"><label class="form-label">Name</label>
              <input class="form-input" [(ngModel)]="rf.roundName" name="rn" required placeholder="e.g., Technical"/></div>
            <div class="form-group"><label class="form-label">Order</label>
              <input class="form-input" [(ngModel)]="rf.roundOrder" name="ro" type="number" required/></div>
          </div>
          <div class="form-group"><label class="form-label">Description</label>
            <input class="form-input" [(ngModel)]="rf.description" name="rd" placeholder="Brief description"/></div>
          <div style="display:flex;gap:12px;justify-content:flex-end">
            <button type="button" class="btn btn-secondary" (click)="showRoundModal=false">Cancel</button>
            <button type="submit" class="btn btn-primary">Add</button>
          </div>
        </form>
      </div>
    </div>
    <ng-template #loadingTpl><div class="loading-overlay"><div class="loading-spinner"></div></div></ng-template>
  `,
  styles: [`.info-row{display:flex;justify-content:space-between;padding:8px 0;border-bottom:1px solid var(--border-color)}.il{font-size:13px;color:var(--text-muted)}.iv{font-size:13px;font-weight:600;text-align:right;max-width:60%}`]
})
export class CompanyDetailComponent implements OnInit {
  company: Company | null = null;
  applications: ApplicationItem[] = [];
  applied = false;
  showRoundModal = false;
  rf: any = { roundOrder: 1 };
  constructor(private route: ActivatedRoute, public api: ApiService, public auth: AuthService) {}
  ngOnInit() {
    const id = +this.route.snapshot.params['id'];
    this.api.getCompany(id).subscribe(c => this.company = c);
    this.api.getApplications({ companyId: id, size: 50 }).subscribe(r => {
      this.applications = r.content;
      this.applied = this.applications.some(a => a.studentId === this.auth.getCurrentUser()?.userId);
    });
  }
  applyToCompany() {
    if (!this.company || this.applied) return;
    this.api.createApplication({ companyId: this.company.id }).subscribe({
      next: () => { this.applied = true; this.ngOnInit(); },
      error: (e) => alert(e.error?.message || 'Failed')
    });
  }
  updateStatus(a: ApplicationItem, s: string) {
    this.api.updateApplication(a.id, { status: s }).subscribe({ next: () => this.ngOnInit() });
  }
  saveRound() {
    if (!this.company) return;
    this.api.addRound(this.company.id, this.rf).subscribe({ next: () => { this.showRoundModal = false; this.ngOnInit(); } });
  }
  getStatusBadge(s: string) { return { UPCOMING: 'badge-applied', ONGOING: 'badge-in-progress', COMPLETED: 'badge-selected' }[s] || ''; }
  getAppStatus(s: string) { return { APPLIED: 'badge-applied', IN_PROGRESS: 'badge-in-progress', SELECTED: 'badge-selected', REJECTED: 'badge-rejected' }[s] || ''; }
}
