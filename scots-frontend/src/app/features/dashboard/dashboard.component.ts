import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { DashboardData } from '../../core/models';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="dashboard" *ngIf="data; else loadingTpl">
      <!-- Stats Row -->
      <div class="grid-4" style="margin-bottom: 28px">
        <div class="stat-card animate-slide-up" *ngFor="let stat of stats; let i = index"
             [style.animation-delay]="(i * 80) + 'ms'">
          <div class="stat-icon" [style.background]="stat.bg">{{ stat.icon }}</div>
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
      </div>

      <!-- Highest Package Card -->
      <div class="grid-2" style="margin-bottom: 28px" *ngIf="showHighestPackage">
        <div class="glass-card highest-pkg-card" style="padding: 24px">
          <div class="highest-pkg-icon">💰</div>
          <div>
            <div class="highest-pkg-label">Highest Package{{ scopeLabel }}</div>
            <div class="highest-pkg-value">₹{{ highestPackageDisplay }} LPA</div>
          </div>
        </div>

        <!-- Department Highest Packages (Principal / Placement Officer) -->
        <div class="glass-card" style="padding: 24px" *ngIf="deptPackageEntries.length > 0">
          <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 16px">💎 Highest Package by Dept</h3>
          <div class="dept-pkg-list">
            <div *ngFor="let dp of deptPackageEntries" class="dept-pkg-item">
              <span class="dept-pkg-name">{{ dp.name }}</span>
              <span class="dept-pkg-val">₹{{ dp.value | number:'1.1-1' }} LPA</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Charts Row -->
      <div class="grid-2" style="margin-bottom: 28px">
        <!-- Status Breakdown -->
        <div class="glass-card" style="padding: 24px">
          <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 20px">Application Status</h3>
          <div class="status-bars">
            <div *ngFor="let item of statusItems" class="status-bar-item">
              <div class="status-bar-header">
                <span class="status-bar-label">{{ item.label }}</span>
                <span class="status-bar-value">{{ item.value }}</span>
              </div>
              <div class="status-bar-track">
                <div class="status-bar-fill" [style.width]="item.percent + '%'" [style.background]="item.color"></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Placement Rate -->
        <div class="glass-card" style="padding: 24px">
          <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 20px">Placement Overview</h3>
          <div class="placement-ring-container">
            <div class="placement-ring">
              <svg viewBox="0 0 120 120" class="ring-svg">
                <circle cx="60" cy="60" r="52" fill="none" stroke="rgba(148,163,184,0.1)" stroke-width="12" />
                <circle cx="60" cy="60" r="52" fill="none"
                  [attr.stroke]="'url(#grad)'"
                  stroke-width="12"
                  stroke-linecap="round"
                  [attr.stroke-dasharray]="circumference"
                  [attr.stroke-dashoffset]="dashOffset"
                  transform="rotate(-90 60 60)"
                  style="transition: stroke-dashoffset 1s ease" />
                <defs>
                  <linearGradient id="grad" x1="0%" y1="0%" x2="100%" y2="100%">
                    <stop offset="0%" stop-color="var(--accent-start)" />
                    <stop offset="100%" stop-color="var(--accent-end)" />
                  </linearGradient>
                </defs>
              </svg>
              <div class="ring-text">
                <div class="ring-value">{{ data.placementPercentage | number:'1.1-1' }}%</div>
                <div class="ring-label">Placed</div>
              </div>
            </div>
            <div class="placement-stats">
              <div class="p-stat">
                <span class="p-stat-value">{{ data.totalPlacements }}</span>
                <span class="p-stat-label">Students Placed</span>
              </div>
              <div class="p-stat" *ngIf="data.totalStudents > 0">
                <span class="p-stat-value">{{ data.totalStudents }}</span>
                <span class="p-stat-label">Total Students</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Department Placements (Principal/Placement Officer) -->
      <div class="glass-card" style="padding: 24px; margin-bottom: 28px"
           *ngIf="deptEntries.length > 0">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 20px">Department-wise Placements</h3>
        <div class="dept-grid">
          <div *ngFor="let dept of deptEntries" class="dept-item">
            <div class="dept-header">
              <span class="dept-name">{{ dept.name }}</span>
              <span class="dept-count">{{ dept.placed }} placed</span>
            </div>
            <div class="status-bar-track">
              <div class="status-bar-fill" [style.width]="dept.percent + '%'"
                   style="background: linear-gradient(90deg, var(--accent-start), var(--accent-end))"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- Top Companies -->
      <div class="glass-card" style="padding: 24px; margin-bottom: 28px"
           *ngIf="data.topCompanies && data.topCompanies.length > 0">
        <h3 style="font-size: 16px; font-weight: 700; margin-bottom: 20px">🏆 Top Companies by Selections</h3>
        <div class="top-companies">
          <div *ngFor="let company of data.topCompanies; let i = index" class="company-rank-item">
            <span class="rank-badge">#{{ i + 1 }}</span>
            <span class="rank-name">{{ company.companyName }}</span>
            <span class="rank-count">{{ company.totalApplications }} applications</span>
          </div>
        </div>
      </div>

      <!-- Recent Applications -->
      <div class="glass-card" style="padding: 24px">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px">
          <h3 style="font-size: 16px; font-weight: 700">Recent Applications</h3>
          <a routerLink="/app/applications" class="btn btn-sm btn-secondary">View All →</a>
        </div>
        <div *ngIf="data.recentApplications.length > 0; else noApps">
          <table class="data-table">
            <thead>
              <tr>
                <th>Student</th>
                <th>Company</th>
                <th>Status</th>
                <th>Applied</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let app of data.recentApplications">
                <td>
                  <div style="font-weight: 600">{{ app.studentName }}</div>
                  <div style="font-size: 12px; color: var(--text-muted)">{{ app.studentDepartment }}</div>
                </td>
                <td>{{ app.companyName }}</td>
                <td>
                  <span class="badge" [ngClass]="getStatusClass(app.status)">{{ formatStatus(app.status) }}</span>
                </td>
                <td style="color: var(--text-muted); font-size: 13px">{{ app.appliedAt | date:'mediumDate' }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <ng-template #noApps>
          <div class="empty-state">
            <div class="empty-state-icon">📋</div>
            <div class="empty-state-text">No recent applications</div>
          </div>
        </ng-template>
      </div>
    </div>

    <ng-template #loadingTpl>
      <div class="dashboard">
        <div class="grid-4" style="margin-bottom: 28px">
          <div *ngFor="let i of [1,2,3,4]" class="skeleton-stat-card">
            <div class="skeleton" style="width:48px;height:48px;border-radius:12px;margin-bottom:12px"></div>
            <div class="skeleton skeleton-text" style="width:60%;height:28px;margin-bottom:8px"></div>
            <div class="skeleton skeleton-text-sm" style="width:40%"></div>
          </div>
        </div>
        <div class="grid-2" style="margin-bottom: 28px">
          <div class="skeleton-stat-card">
            <div class="skeleton skeleton-text" style="width:50%;height:18px;margin-bottom:20px"></div>
            <div *ngFor="let i of [1,2,3,4]" style="margin-bottom:16px">
              <div class="skeleton skeleton-text-sm" style="width:30%;margin-bottom:6px"></div>
              <div class="skeleton" style="width:100%;height:8px;border-radius:4px"></div>
            </div>
          </div>
          <div class="skeleton-stat-card">
            <div class="skeleton skeleton-text" style="width:50%;height:18px;margin-bottom:20px"></div>
            <div style="display:flex;align-items:center;justify-content:center;padding:20px">
              <div class="skeleton skeleton-circle" style="width:140px;height:140px"></div>
            </div>
          </div>
        </div>
        <div class="skeleton-stat-card">
          <div class="skeleton skeleton-text" style="width:40%;height:18px;margin-bottom:20px"></div>
          <div *ngFor="let i of [1,2,3,4,5]" class="skeleton-table-row">
            <div class="skeleton" style="width:36px;height:36px;border-radius:8px"></div>
            <div style="flex:1">
              <div class="skeleton skeleton-text" style="width:50%"></div>
              <div class="skeleton skeleton-text-sm" style="width:30%"></div>
            </div>
            <div class="skeleton" style="width:60px;height:22px;border-radius:20px"></div>
            <div class="skeleton skeleton-text-sm" style="width:80px"></div>
          </div>
        </div>
      </div>
    </ng-template>
  `,
  styles: [`
    .status-bars { display: flex; flex-direction: column; gap: 16px; }
    .status-bar-header { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 13px; }
    .status-bar-label { color: var(--text-secondary); font-weight: 500; }
    .status-bar-value { color: var(--text-primary); font-weight: 700; }
    .status-bar-track { height: 8px; background: rgba(148,163,184,0.1); border-radius: 4px; overflow: hidden; }
    .status-bar-fill { height: 100%; border-radius: 4px; transition: width 0.8s ease; }

    .placement-ring-container { display: flex; align-items: center; gap: 32px; flex-wrap: wrap; justify-content: center; }
    .placement-ring { position: relative; width: 160px; height: 160px; }
    .ring-svg { width: 100%; height: 100%; }
    .ring-text {
      position: absolute; inset: 0; display: flex; flex-direction: column;
      align-items: center; justify-content: center;
    }
    .ring-value { font-size: 28px; font-weight: 800; color: var(--text-primary); }
    .ring-label { font-size: 12px; color: var(--text-muted); }
    .placement-stats { display: flex; flex-direction: column; gap: 16px; }
    .p-stat { display: flex; flex-direction: column; }
    .p-stat-value { font-size: 24px; font-weight: 800; color: var(--text-primary); }
    .p-stat-label { font-size: 12px; color: var(--text-muted); }

    .dept-grid { display: flex; flex-direction: column; gap: 16px; }
    .dept-header { display: flex; justify-content: space-between; margin-bottom: 6px; }
    .dept-name { font-size: 13px; font-weight: 600; }
    .dept-count { font-size: 12px; color: var(--accent-mid); font-weight: 600; }

    .top-companies { display: flex; flex-direction: column; gap: 12px; }
    .company-rank-item {
      display: flex; align-items: center; gap: 12px; padding: 12px 16px;
      background: var(--bg-input); border-radius: 10px;
    }
    .rank-badge {
      width: 28px; height: 28px; border-radius: 8px;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-mid));
      display: flex; align-items: center; justify-content: center;
      font-weight: 800; font-size: 12px; color: white;
    }
    .rank-name { flex: 1; font-weight: 600; }
    .rank-count { font-size: 12px; color: var(--accent-end); font-weight: 600; }

    .highest-pkg-card {
      display: flex; align-items: center; gap: 20px;
    }
    .highest-pkg-icon { font-size: 40px; }
    .highest-pkg-label { font-size: 13px; color: var(--text-muted); font-weight: 600; text-transform: uppercase; letter-spacing: 0.5px; }
    .highest-pkg-value {
      font-size: 28px; font-weight: 800; margin-top: 4px;
      background: linear-gradient(135deg, #f59e0b, #eab308);
      -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;
    }

    .dept-pkg-list { display: flex; flex-direction: column; gap: 10px; }
    .dept-pkg-item {
      display: flex; justify-content: space-between; padding: 10px 14px;
      background: var(--bg-input); border-radius: 8px;
    }
    .dept-pkg-name { font-size: 13px; font-weight: 600; }
    .dept-pkg-val { font-size: 13px; font-weight: 700; color: #f59e0b; }
  `]
})
export class DashboardComponent implements OnInit {
  data: DashboardData | null = null;
  stats: { icon: string; value: string | number; label: string; bg: string }[] = [];
  statusItems: { label: string; value: number; percent: number; color: string }[] = [];
  deptEntries: { name: string; placed: number; percent: number }[] = [];
  deptPackageEntries: { name: string; value: number }[] = [];

  circumference = 2 * Math.PI * 52;
  dashOffset = this.circumference;

  constructor(private api: ApiService, public auth: AuthService) {}

  ngOnInit() {
    this.api.getDashboard().subscribe(data => {
      this.data = data;
      this.buildStats();
      this.buildStatusItems();
      this.buildDeptEntries();
      this.buildDeptPackages();

      setTimeout(() => {
        const pct = Math.min(data.placementPercentage, 100);
        this.dashOffset = this.circumference * (1 - pct / 100);
      }, 100);
    });
  }

  get showHighestPackage(): boolean {
    return this.data?.highestPackageInScope != null && this.data.highestPackageInScope > 0;
  }

  get highestPackageDisplay(): string {
    const val = this.data?.highestPackageInScope;
    return val != null ? val.toFixed(1) : '0.0';
  }

  get scopeLabel(): string {
    const role = this.auth.getRole();
    if (role === 'HOD') return ' (Department)';
    if (role === 'FACULTY') return ' (Class)';
    return ' (Overall)';
  }

  private buildStats() {
    const d = this.data!;
    const role = this.auth.getRole();

    this.stats = [];
    if (role !== 'STUDENT') {
      this.stats.push({ icon: '👨‍🎓', value: d.totalStudents, label: 'Total Students', bg: 'rgba(59,130,246,0.15)' });
    }
    this.stats.push({ icon: '🏢', value: d.totalCompanies, label: 'Companies', bg: 'rgba(139,92,246,0.15)' });
    this.stats.push({ icon: '📋', value: d.totalApplications, label: 'Applications', bg: 'rgba(245,158,11,0.15)' });
    this.stats.push({ icon: '✅', value: d.totalPlacements, label: 'Placements', bg: 'rgba(16,185,129,0.15)' });
  }

  private buildStatusItems() {
    const sb = this.data!.statusBreakdown || {};
    const total = Object.values(sb).reduce((a, b) => a + b, 0) || 1;
    this.statusItems = [
      { label: 'Applied', value: sb['APPLIED'] || 0, percent: ((sb['APPLIED'] || 0) / total) * 100, color: 'var(--status-applied)' },
      { label: 'In Progress', value: sb['IN_PROGRESS'] || 0, percent: ((sb['IN_PROGRESS'] || 0) / total) * 100, color: 'var(--status-in-progress)' },
      { label: 'Selected', value: sb['SELECTED'] || 0, percent: ((sb['SELECTED'] || 0) / total) * 100, color: 'var(--status-selected)' },
      { label: 'Rejected', value: sb['REJECTED'] || 0, percent: ((sb['REJECTED'] || 0) / total) * 100, color: 'var(--status-rejected)' },
    ];
  }

  private buildDeptEntries() {
    const dp = this.data!.departmentWisePlacements || {};
    const max = Math.max(...Object.values(dp), 1);
    this.deptEntries = Object.entries(dp).map(([name, placed]) => ({
      name, placed, percent: (placed / max) * 100
    }));
  }

  private buildDeptPackages() {
    const hp = this.data!.highestPackageByDepartment || {};
    this.deptPackageEntries = Object.entries(hp).map(([name, value]) => ({ name, value }));
  }

  getStatusClass(status: string): string {
    const map: any = { APPLIED: 'badge-applied', IN_PROGRESS: 'badge-in-progress', SELECTED: 'badge-selected', REJECTED: 'badge-rejected' };
    return map[status] || '';
  }

  formatStatus(status: string): string {
    return status.replace(/_/g, ' ');
  }
}
