import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError, Subject } from 'rxjs';
import { By } from '@angular/platform-browser';
import { ActivatedRoute, Router, convertToParamMap } from '@angular/router';
import { provideRouter } from '@angular/router';

import { LoginComponent } from './login';
import { AuthService } from '../../services/auth.service';

describe('LoginComponent (AAA)', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let component: LoginComponent;

  let authSpy: { login: ReturnType<typeof vi.fn> };
  let router: Router;
  const activatedRouteStub = {
    snapshot: { queryParamMap: convertToParamMap({}) },
  };

  beforeEach(async () => {
    authSpy = { login: vi.fn() };
    activatedRouteStub.snapshot = { queryParamMap: convertToParamMap({}) };

    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [
        provideRouter([]),
        { provide: AuthService, useValue: authSpy },
        // After provideRouter so this stub wins over the router's root ActivatedRoute.
        { provide: ActivatedRoute, useValue: activatedRouteStub },
      ],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    vi.spyOn(router, 'navigateByUrl').mockResolvedValue(true);

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  function getSubmitBtn(): HTMLButtonElement {
    return fixture.debugElement.query(By.css('button[type="submit"]')).nativeElement;
  }

  it('should create login component', () => {
    expect(component).toBeTruthy();
  });

  it('submit(): should not call auth.login when email and password are empty', () => {
    component.email = '';
    component.password = '';

    component.submit();
    fixture.detectChanges();

    expect(authSpy.login).not.toHaveBeenCalled();
    expect(component.emailError).toBe('Email is required.');
    expect(component.passwordError).toBe('Password is required.');
  });

  it('submit(): should not call auth.login when email format is invalid', () => {
    component.email = 'wrong-email';
    component.password = 'admin123';

    component.submit();
    fixture.detectChanges();

    expect(authSpy.login).not.toHaveBeenCalled();
    expect(component.emailError).toBe('Enter a valid email address.');
  });

  it('submit(): should call auth.login and set loading=true while request is pending', () => {
    const pending$ = new Subject<{ email: string; role?: string }>();
    authSpy.login.mockReturnValue(pending$.asObservable());

    component.email = 'admin@demo.com';
    component.password = 'admin123';
    component.error.set('old error');

    component.submit();
    fixture.detectChanges();

    expect(component.error()).toBe('');
    expect(component.loading()).toBe(true);
    expect(authSpy.login).toHaveBeenCalledWith({
      email: 'admin@demo.com',
      password: 'admin123',
    });

    pending$.complete();
  });

  it('submit(): success should navigate to /movies and stop loading', async () => {
    authSpy.login.mockReturnValue(of({ email: 'admin@demo.com', role: 'USER' }));

    component.email = 'admin@demo.com';
    component.password = 'admin123';

    component.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('');
    expect(router.navigate).toHaveBeenCalledWith(['/movies']);
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('submit(): success with returnUrl -> navigateByUrl to safe internal path (AAA)', async () => {
    activatedRouteStub.snapshot = {
      queryParamMap: convertToParamMap({ returnUrl: '/cart' }),
    };
    authSpy.login.mockReturnValue(of({ email: 'admin@demo.com', role: 'USER' }));

    component.email = 'admin@demo.com';
    component.password = 'admin123';

    component.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(router.navigateByUrl).toHaveBeenCalledWith('/cart');
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('submit(): success ignores unsafe returnUrl (AAA)', async () => {
    activatedRouteStub.snapshot = {
      queryParamMap: convertToParamMap({ returnUrl: '//evil.example/phish' }),
    };
    authSpy.login.mockReturnValue(of({ email: 'admin@demo.com', role: 'USER' }));

    component.email = 'admin@demo.com';
    component.password = 'admin123';

    component.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(router.navigate).toHaveBeenCalledWith(['/movies']);
    expect(router.navigateByUrl).not.toHaveBeenCalled();
  });

  it('submit(): backend error should show general error and stop loading', async () => {
    authSpy.login.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Invalid email or password',
        },
      })),
    );

    component.email = 'wrong@demo.com';
    component.password = 'wrong123';

    component.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('Invalid email or password');
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('submit(): backend error fallback should show invalid login message', async () => {
    authSpy.login.mockReturnValue(throwError(() => ({})));

    component.email = 'wrong@demo.com';
    component.password = 'wrong123';

    component.submit();
    fixture.detectChanges();
    await fixture.whenStable();

    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('Invalid email or password.');
  });

  it('markTouched(): should clear general error when user types again', () => {
    component.error.set('Invalid email or password.');

    component.markTouched('email');

    expect(component.error()).toBe('');
  });

  it('template: submit button should exist and be enabled when not loading', () => {
    fixture.detectChanges();

    expect(getSubmitBtn()).toBeTruthy();
    expect(getSubmitBtn().disabled).toBe(false);
  });

  it('template: submit button should be disabled while loading', () => {
    component.loading.set(true);
    fixture.detectChanges();

    expect(getSubmitBtn().disabled).toBe(true);
  });

  it('template: should enable submit button when form becomes valid', async () => {
    const emailInput = fixture.debugElement.query(By.css('#email'))
      .nativeElement as HTMLInputElement;
    const passInput = fixture.debugElement.query(By.css('#password'))
      .nativeElement as HTMLInputElement;

    emailInput.value = 'admin@demo.com';
    emailInput.dispatchEvent(new Event('input'));

    passInput.value = 'admin123';
    passInput.dispatchEvent(new Event('input'));

    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    expect(getSubmitBtn().disabled).toBe(false);
  });

  it('template: should render error alert when error signal has value', () => {
    component.error.set('Invalid email or password.');
    fixture.detectChanges();

    const alert = fixture.debugElement.query(By.css('.alert'));
    expect(alert).toBeTruthy();
    expect(alert.nativeElement.textContent).toContain('Invalid email or password.');
  });
});
