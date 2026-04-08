import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-admin-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="login-page">
      <div class="login-bg"></div>
      <div class="login-container animate-slide-up">
        <div class="login-card">
          <div class="login-header">
            <div class="login-logo">🔐</div>
            <h1 class="login-title">Admin Portal</h1>
            <p class="login-subtitle">Principal, HOD, Faculty & Placement Officer</p>
          </div>

          <form (ngSubmit)="onLogin()" class="login-form">
            <div class="form-group">
              <label class="form-label">Username</label>
              <input
                class="form-input"
                type="text"
                [(ngModel)]="username"
                name="username"
                placeholder="Enter admin username"
                required
                autocomplete="username"
                id="admin-username" />
            </div>

            <div class="form-group">
              <label class="form-label">Password</label>
              <input
                class="form-input"
                type="password"
                [(ngModel)]="password"
                name="password"
                placeholder="Enter your password"
                required
                autocomplete="current-password"
                id="admin-password" />
            </div>

            <div *ngIf="error" class="error-message">
              ⚠️ {{ error }}
            </div>

            <button
              type="submit"
              class="btn btn-primary login-btn"
              [disabled]="loading"
              id="admin-login-btn">
              <span *ngIf="loading" class="loading-spinner" style="width:18px;height:18px;border-width:2px;"></span>
              {{ loading ? 'Signing in...' : 'Sign In' }}
            </button>
          </form>

          <div class="demo-credentials">
            <p class="demo-title">Demo Accounts</p>
            <div class="demo-grid">
              <button *ngFor="let demo of demoUsers" class="demo-btn" (click)="fillDemo(demo)">
                <span class="demo-role">{{ demo.role }}</span>
                <span class="demo-user">{{ demo.username }}</span>
              </button>
            </div>
            <p class="demo-note">Password: <code>ajmal123</code></p>
          </div>

          <div class="login-footer">
            <a routerLink="/student-login" class="switch-link">← Student Login</a>
            <a routerLink="/login" class="switch-link back-link">Back</a>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .login-page {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;
    }
    .login-bg {
      position: absolute;
      inset: 0;
      background:
        radial-gradient(ellipse at 30% 20%, rgba(139, 92, 246, 0.15) 0%, transparent 50%),
        radial-gradient(ellipse at 70% 80%, rgba(99, 102, 241, 0.1) 0%, transparent 50%),
        var(--bg-primary);
    }
    .login-container {
      position: relative;
      z-index: 1;
      width: 100%;
      max-width: 440px;
      padding: 20px;
    }
    .login-card {
      background: var(--bg-card);
      border: 1px solid var(--border-color);
      border-radius: 24px;
      padding: 40px 36px;
      backdrop-filter: blur(20px);
      box-shadow: var(--shadow-lg);
    }
    .login-header {
      text-align: center;
      margin-bottom: 36px;
    }
    .login-logo { font-size: 48px; margin-bottom: 12px; }
    .login-title {
      font-size: 28px;
      font-weight: 800;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-end));
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
    .login-subtitle {
      font-size: 13px;
      color: var(--text-muted);
      margin-top: 4px;
    }
    .login-form { display: flex; flex-direction: column; gap: 20px; }
    .login-btn { width: 100%; padding: 14px; font-size: 15px; border-radius: 12px; margin-top: 8px; }
    .error-message {
      padding: 12px 16px;
      background: rgba(239, 68, 68, 0.1);
      border: 1px solid rgba(239, 68, 68, 0.3);
      border-radius: 10px;
      color: var(--status-rejected);
      font-size: 13px;
    }
    .demo-credentials {
      margin-top: 28px;
      padding-top: 24px;
      border-top: 1px solid var(--border-color);
    }
    .demo-title {
      font-size: 11px; font-weight: 700; color: var(--text-muted);
      text-transform: uppercase; letter-spacing: 1px; margin-bottom: 12px; text-align: center;
    }
    .demo-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
    .demo-btn {
      display: flex; flex-direction: column; align-items: center; gap: 2px;
      padding: 10px 8px; background: var(--bg-input); border: 1px solid var(--border-color);
      border-radius: 10px; cursor: pointer; transition: all 150ms ease; color: var(--text-secondary);
    }
    .demo-btn:hover {
      border-color: var(--border-active); background: var(--bg-card-hover); color: var(--text-primary);
    }
    .demo-role {
      font-size: 10px; font-weight: 700; text-transform: uppercase;
      letter-spacing: 0.5px; color: var(--accent-mid);
    }
    .demo-user { font-size: 12px; }
    .demo-note {
      text-align: center; font-size: 12px; color: var(--text-muted); margin-top: 12px;
    }
    .demo-note code {
      background: var(--bg-input); padding: 2px 8px; border-radius: 6px; color: var(--accent-end);
    }
    .login-footer {
      display: flex; justify-content: space-between; margin-top: 24px; padding-top: 16px;
      border-top: 1px solid var(--border-color);
    }
    .switch-link {
      font-size: 13px; color: var(--accent-mid); text-decoration: none; font-weight: 600;
      transition: color 150ms ease;
    }
    .switch-link:hover { color: var(--accent-end); }
  `]
})
export class AdminLoginComponent {
  username = '';
  password = '';
  loading = false;
  error = '';

  demoUsers = [
    { username: 'principal', role: 'Principal' },
    { username: 'hod_cse', role: 'HOD' },
    { username: 'faculty_cse', role: 'Faculty' },
    { username: 'placement_officer', role: 'Placement' }
  ];

  constructor(private auth: AuthService, private router: Router) {
    if (auth.isLoggedIn()) {
      this.router.navigate(['/app/dashboard']);
    }
  }

  fillDemo(demo: { username: string }) {
    this.username = demo.username;
    this.password = 'ajmal123';
  }

  onLogin() {
    this.loading = true;
    this.error = '';
    this.auth.login({ username: this.username, password: this.password }).subscribe({
      next: () => {
        this.router.navigate(['/app/dashboard']);
      },
      error: (err) => {
        this.loading = false;
        this.error = err.error?.message || 'Invalid credentials. Please try again.';
      }
    });
  }
}
