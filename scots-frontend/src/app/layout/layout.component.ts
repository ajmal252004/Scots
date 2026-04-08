import { Component, OnInit, OnDestroy } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { ApiService } from '../core/api.service';
import { CommonModule } from '@angular/common';
import { interval, Subscription } from 'rxjs';

interface ToastItem {
  id: number;
  message: string;
  exiting: boolean;
}

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  template: `
    <div class="layout">
      <!-- Sidebar -->
      <aside class="sidebar" [class.collapsed]="sidebarCollapsed">
        <div class="sidebar-header">
          <div class="logo" *ngIf="!sidebarCollapsed">
            <span class="logo-icon">🎓</span>
            <span class="logo-text">SCOTS</span>
          </div>
          <button class="btn-icon toggle-btn" (click)="sidebarCollapsed = !sidebarCollapsed">
            {{ sidebarCollapsed ? '☰' : '✕' }}
          </button>
        </div>

        <nav class="sidebar-nav">
          <a routerLink="/app/dashboard" routerLinkActive="active" class="nav-item">
            <span class="nav-icon">📊</span>
            <span class="nav-label" *ngIf="!sidebarCollapsed">Dashboard</span>
          </a>

          <a *ngIf="canManageUsers" routerLink="/app/users" routerLinkActive="active" class="nav-item">
            <span class="nav-icon">👥</span>
            <span class="nav-label" *ngIf="!sidebarCollapsed">{{ usersNavLabel }}</span>
          </a>

          <a routerLink="/app/companies" routerLinkActive="active" class="nav-item">
            <span class="nav-icon">🏢</span>
            <span class="nav-label" *ngIf="!sidebarCollapsed">{{ companiesNavLabel }}</span>
          </a>

          <a routerLink="/app/applications" routerLinkActive="active" class="nav-item">
            <span class="nav-icon">📋</span>
            <span class="nav-label" *ngIf="!sidebarCollapsed">{{ applicationsNavLabel }}</span>
          </a>
        </nav>

        <div class="sidebar-footer" *ngIf="!sidebarCollapsed">
          <div class="user-info">
            <div class="user-avatar">{{ userInitials }}</div>
            <div class="user-details">
              <div class="user-name">{{ auth.getCurrentUser()?.fullName }}</div>
              <div class="user-role">
                <span class="badge badge-role">{{ formatRole(auth.getRole()) }}</span>
              </div>
            </div>
          </div>
          <button class="btn btn-sm btn-secondary" style="width:100%;margin-top:12px" (click)="auth.logout()">
            🚪 Logout
          </button>
        </div>
      </aside>

      <!-- Main Content -->
      <main class="main-content">
        <header class="top-header">
          <div>
            <h2 class="greeting">Welcome back, {{ firstName }} 👋</h2>
            <p class="greeting-sub">Here's what's happening today</p>
          </div>
          <div class="header-actions">
            <button class="notification-bell" (click)="toggleNotifications()" title="Notifications">
              🔔
              <span *ngIf="unreadCount > 0" class="notification-badge">{{ unreadCount > 9 ? '9+' : unreadCount }}</span>
            </button>
            <span class="badge badge-role">{{ formatRole(auth.getRole()) }}</span>
          </div>
        </header>

        <!-- Notification Panel -->
        <div class="notification-panel" *ngIf="showNotifications">
          <div class="notification-panel-header">
            <h3>Notifications</h3>
            <button class="btn btn-sm btn-secondary" (click)="markAllRead()">Mark all read</button>
          </div>
          <div class="notification-list" *ngIf="notifications.length > 0; else noNotifs">
            <div *ngFor="let n of notifications"
                 class="notification-item" [class.unread]="!n.read"
                 (click)="markRead(n)">
              <div class="notification-msg">{{ n.message }}</div>
              <div class="notification-time">{{ n.createdAt | date:'short' }}</div>
            </div>
          </div>
          <ng-template #noNotifs>
            <div class="empty-state" style="padding: 24px">
              <div class="empty-state-icon" style="font-size: 32px">🔕</div>
              <div class="empty-state-text" style="font-size: 13px">No notifications</div>
            </div>
          </ng-template>
        </div>

        <div class="content-area animate-fade-in">
          <router-outlet />
        </div>
      </main>
    </div>

    <!-- Toast Notifications -->
    <div class="toast-container">
      <div *ngFor="let toast of toasts"
           class="toast" [class.toast-exit]="toast.exiting" (click)="dismissToast(toast)">
        <span class="toast-icon">🏢</span>
        <div class="toast-body">
          <div class="toast-title">New Company Alert</div>
          <div class="toast-message">{{ toast.message }}</div>
        </div>
        <button class="toast-close" (click)="dismissToast(toast); $event.stopPropagation()">✕</button>
      </div>
    </div>
  `,
  styles: [`
    .layout { display: flex; height: 100vh; overflow: hidden; }

    .sidebar {
      width: 260px; background: var(--bg-sidebar); border-right: 1px solid var(--border-color);
      display: flex; flex-direction: column; transition: width 250ms ease; flex-shrink: 0; z-index: 10;
    }
    .sidebar.collapsed { width: 68px; }

    .sidebar-header {
      padding: 20px; display: flex; align-items: center; justify-content: space-between;
      border-bottom: 1px solid var(--border-color);
    }
    .logo { display: flex; align-items: center; gap: 10px; }
    .logo-icon { font-size: 24px; }
    .logo-text {
      font-size: 20px; font-weight: 800;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-end));
      -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text;
    }
    .toggle-btn {
      background: none !important; border: none !important;
      color: var(--text-secondary); font-size: 18px; cursor: pointer;
    }

    .sidebar-nav {
      flex: 1; padding: 12px; display: flex; flex-direction: column; gap: 4px; overflow-y: auto;
    }
    .nav-item {
      display: flex; align-items: center; gap: 12px; padding: 12px 16px; border-radius: 10px;
      color: var(--text-secondary); text-decoration: none; font-size: 14px; font-weight: 500;
      transition: all 150ms ease;
    }
    .nav-item:hover { background: rgba(99, 102, 241, 0.08); color: var(--text-primary); }
    .nav-item.active {
      background: linear-gradient(135deg, rgba(99, 102, 241, 0.15), rgba(139, 92, 246, 0.1));
      color: var(--accent-end); border: 1px solid rgba(99, 102, 241, 0.2);
    }
    .nav-icon { font-size: 18px; }

    .sidebar-footer { padding: 16px; border-top: 1px solid var(--border-color); }
    .user-info { display: flex; align-items: center; gap: 12px; }
    .user-avatar {
      width: 40px; height: 40px; border-radius: 10px;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-mid));
      display: flex; align-items: center; justify-content: center;
      font-weight: 700; font-size: 14px; color: white; flex-shrink: 0;
    }
    .user-name { font-size: 13px; font-weight: 600; color: var(--text-primary); }
    .user-role { margin-top: 2px; }

    .main-content { flex: 1; display: flex; flex-direction: column; overflow: hidden; position: relative; }
    .top-header {
      padding: 20px 32px; display: flex; align-items: center; justify-content: space-between;
      border-bottom: 1px solid var(--border-color); background: var(--bg-secondary);
    }
    .greeting { font-size: 20px; font-weight: 700; }
    .greeting-sub { font-size: 13px; color: var(--text-muted); margin-top: 2px; }
    .header-actions { display: flex; align-items: center; gap: 16px; }

    .notification-bell {
      position: relative; background: var(--bg-card); border: 1px solid var(--border-color);
      border-radius: 10px; padding: 8px 12px; cursor: pointer; font-size: 18px;
      transition: all 150ms ease;
    }
    .notification-bell:hover { border-color: var(--border-active); background: var(--bg-card-hover); }
    .notification-badge {
      position: absolute; top: -4px; right: -4px; background: var(--status-rejected);
      color: white; font-size: 10px; font-weight: 700; min-width: 18px; height: 18px;
      border-radius: 9px; display: flex; align-items: center; justify-content: center;
      padding: 0 4px; border: 2px solid var(--bg-secondary);
    }

    .notification-panel {
      position: absolute; top: 72px; right: 20px; width: 380px; max-height: 420px;
      background: var(--bg-card); border: 1px solid var(--border-color); border-radius: 16px;
      box-shadow: var(--shadow-lg); z-index: 100; overflow: hidden;
      animation: slideUp 200ms ease;
    }
    .notification-panel-header {
      display: flex; justify-content: space-between; align-items: center;
      padding: 16px 20px; border-bottom: 1px solid var(--border-color);
    }
    .notification-panel-header h3 { font-size: 15px; font-weight: 700; }
    .notification-list { overflow-y: auto; max-height: 340px; }
    .notification-item {
      padding: 14px 20px; border-bottom: 1px solid var(--border-color);
      cursor: pointer; transition: background 150ms ease;
    }
    .notification-item:hover { background: var(--bg-card-hover); }
    .notification-item.unread { background: rgba(99, 102, 241, 0.05); border-left: 3px solid var(--accent-start); }
    .notification-msg { font-size: 13px; color: var(--text-primary); line-height: 1.5; }
    .notification-time { font-size: 11px; color: var(--text-muted); margin-top: 4px; }

    .content-area { flex: 1; padding: 28px 32px; overflow-y: auto; }

    @media (max-width: 768px) {
      .sidebar { position: fixed; height: 100vh; }
      .sidebar.collapsed { width: 0; overflow: hidden; }
      .content-area { padding: 16px; }
      .top-header { padding: 16px; }
      .notification-panel { width: calc(100vw - 40px); right: 10px; }
    }
  `]
})
export class LayoutComponent implements OnInit, OnDestroy {
  sidebarCollapsed = false;
  unreadCount = 0;
  previousUnreadCount = 0;
  showNotifications = false;
  notifications: any[] = [];
  toasts: ToastItem[] = [];
  private toastIdCounter = 0;
  private pollSub?: Subscription;

  constructor(public auth: AuthService, private api: ApiService) {}

  ngOnInit() {
    this.loadUnreadCount();
    // Poll every 10 seconds for real-time feel
    this.pollSub = interval(10000).subscribe(() => this.loadUnreadCount());
  }

  ngOnDestroy() {
    this.pollSub?.unsubscribe();
  }

  // ---------- Role-based navigation labels ----------

  get canManageUsers(): boolean {
    return this.auth.hasRole('PRINCIPAL', 'HOD', 'FACULTY');
  }

  get usersNavLabel(): string {
    const role = this.auth.getRole();
    if (role === 'PRINCIPAL') return 'Manage HODs';
    if (role === 'HOD') return 'Manage Faculty';
    if (role === 'FACULTY') return 'Manage Students';
    return 'Users';
  }

  get companiesNavLabel(): string {
    const role = this.auth.getRole();
    if (role === 'STUDENT') return 'Available Companies';
    if (role === 'PLACEMENT_OFFICER') return 'Manage Companies';
    return 'Companies';
  }

  get applicationsNavLabel(): string {
    const role = this.auth.getRole();
    if (role === 'STUDENT') return 'My Applications';
    return 'Applications';
  }

  get firstName(): string {
    const name = this.auth.getCurrentUser()?.fullName || '';
    return name.split(' ')[0] || '';
  }

  get userInitials(): string {
    const name = this.auth.getCurrentUser()?.fullName || '';
    return name.split(' ').map(n => n[0]).join('').substring(0, 2).toUpperCase();
  }

  formatRole(role: string): string {
    return role.replace(/_/g, ' ');
  }

  // ---------- Notifications ----------

  loadUnreadCount() {
    this.api.getUnreadCount().subscribe({
      next: (res) => {
        const newCount = res.count;
        // Show toast if count increased (new notification arrived)
        if (newCount > this.previousUnreadCount && this.previousUnreadCount >= 0) {
          const diff = newCount - this.previousUnreadCount;
          // Fetch latest notifications to get the message
          this.api.getNotifications({ size: diff }).subscribe({
            next: (page) => {
              const unreadNew = page.content.filter(n => !n.read);
              unreadNew.forEach(n => this.showToast(n.message));
            }
          });
        }
        this.previousUnreadCount = newCount;
        this.unreadCount = newCount;
      },
      error: () => {}
    });
  }

  toggleNotifications() {
    this.showNotifications = !this.showNotifications;
    if (this.showNotifications) {
      this.api.getNotifications({ size: 20 }).subscribe({
        next: (page) => this.notifications = page.content,
        error: () => {}
      });
    }
  }

  markAllRead() {
    this.api.markAllNotificationsRead().subscribe({
      next: () => {
        this.unreadCount = 0;
        this.previousUnreadCount = 0;
        this.notifications.forEach(n => n.read = true);
      }
    });
  }

  markRead(n: any) {
    if (!n.read) {
      this.api.markNotificationRead(n.id).subscribe({
        next: () => {
          n.read = true;
          this.unreadCount = Math.max(0, this.unreadCount - 1);
          this.previousUnreadCount = this.unreadCount;
        }
      });
    }
  }

  // ---------- Toast system ----------

  showToast(message: string) {
    const toast: ToastItem = { id: ++this.toastIdCounter, message, exiting: false };
    this.toasts.push(toast);

    // Auto-dismiss after 5 seconds
    setTimeout(() => this.dismissToast(toast), 5000);
  }

  dismissToast(toast: ToastItem) {
    toast.exiting = true;
    setTimeout(() => {
      this.toasts = this.toasts.filter(t => t.id !== toast.id);
    }, 300);
  }
}
