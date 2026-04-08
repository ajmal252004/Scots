import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-login-selector',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="selector-page">
      <div class="selector-bg"></div>
      <div class="selector-container animate-slide-up">
        <div class="selector-card">
          <div class="selector-header">
            <div class="selector-logo">🎓</div>
            <h1 class="selector-title">SCOTS</h1>
            <p class="selector-subtitle">Smart Career Outcome Tracking System</p>
          </div>

          <div class="selector-options">
            <a routerLink="/student-login" class="selector-btn student-btn">
              <span class="selector-btn-icon">👨‍🎓</span>
              <span class="selector-btn-title">Student Login</span>
              <span class="selector-btn-desc">Access your placement dashboard</span>
            </a>

            <a routerLink="/admin-login" class="selector-btn admin-btn">
              <span class="selector-btn-icon">🔐</span>
              <span class="selector-btn-title">Admin Login</span>
              <span class="selector-btn-desc">Principal, HOD, Faculty & Placement Officer</span>
            </a>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .selector-page {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;
    }
    .selector-bg {
      position: absolute;
      inset: 0;
      background:
        radial-gradient(ellipse at 20% 20%, rgba(99, 102, 241, 0.2) 0%, transparent 50%),
        radial-gradient(ellipse at 80% 80%, rgba(139, 92, 246, 0.15) 0%, transparent 50%),
        radial-gradient(ellipse at 50% 50%, rgba(59, 130, 246, 0.08) 0%, transparent 60%),
        var(--bg-primary);
    }
    .selector-container {
      position: relative;
      z-index: 1;
      width: 100%;
      max-width: 480px;
      padding: 20px;
    }
    .selector-card {
      background: var(--bg-card);
      border: 1px solid var(--border-color);
      border-radius: 28px;
      padding: 48px 40px;
      backdrop-filter: blur(20px);
      box-shadow: var(--shadow-lg);
    }
    .selector-header {
      text-align: center;
      margin-bottom: 40px;
    }
    .selector-logo {
      font-size: 56px;
      margin-bottom: 16px;
      filter: drop-shadow(0 4px 12px rgba(99, 102, 241, 0.3));
    }
    .selector-title {
      font-size: 36px;
      font-weight: 800;
      background: linear-gradient(135deg, var(--accent-start), var(--accent-end));
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
    }
    .selector-subtitle {
      font-size: 14px;
      color: var(--text-muted);
      margin-top: 6px;
    }
    .selector-options {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .selector-btn {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px 24px;
      border-radius: 16px;
      border: 1px solid var(--border-color);
      background: var(--bg-input);
      text-decoration: none;
      color: var(--text-primary);
      transition: all 250ms ease;
      cursor: pointer;
    }
    .selector-btn:hover {
      border-color: var(--border-active);
      background: var(--bg-card-hover);
      box-shadow: var(--shadow-glow);
      transform: translateY(-2px);
    }
    .selector-btn-icon {
      font-size: 32px;
      flex-shrink: 0;
    }
    .selector-btn-title {
      font-size: 16px;
      font-weight: 700;
      display: block;
    }
    .selector-btn-desc {
      font-size: 12px;
      color: var(--text-muted);
      display: block;
      margin-top: 2px;
    }
    .student-btn:hover {
      border-color: rgba(59, 130, 246, 0.5);
      box-shadow: 0 0 30px rgba(59, 130, 246, 0.15);
    }
    .admin-btn:hover {
      border-color: rgba(139, 92, 246, 0.5);
      box-shadow: 0 0 30px rgba(139, 92, 246, 0.15);
    }
  `]
})
export class LoginSelectorComponent {}
