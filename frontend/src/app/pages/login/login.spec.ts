import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError, Subject } from 'rxjs';
import { By } from '@angular/platform-browser';
import { Router } from '@angular/router';

import { LoginComponent } from './login';
import { AuthService } from '../../services/auth.service';

describe('LoginComponent (AAA)', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let component: LoginComponent;

  // spies (vitest)
  let authSpy: { login: ReturnType<typeof vi.fn> };
  let routerSpy: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(async () => {
    authSpy = { login: vi.fn() };
    routerSpy = { navigate: vi.fn() };

    await TestBed.configureTestingModule({
      imports: [LoginComponent], // standalone
      providers: [
        { provide: AuthService, useValue: authSpy },
        { provide: Router, useValue: routerSpy },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  function getSubmitBtn(): HTMLButtonElement {
    return fixture.debugElement.query(By.css('button[type="submit"]')).nativeElement;
  }

  it('should create (AAA)', () => {
    // Arrange: done in beforeEach
    // Act: none
    // Assert
    expect(component).toBeTruthy();
  });

  it('submit(): should call auth.login and set loading=true while request is pending (AAA)', () => {
    // Arrange
    const pending$ = new Subject<{ token: string }>();
    authSpy.login.mockReturnValue(pending$.asObservable());

    component.email = 'admin@demo.com';
    component.password = 'admin123';
    component.error = 'old error';

    // Act
    component.submit();

    // Assert (still pending => loading must still be true)
    expect(component.error).toBe('');
    expect(component.loading).toBe(true);
    expect(authSpy.login).toHaveBeenCalledWith({
      email: 'admin@demo.com',
      password: 'admin123',
    });

    // cleanup (optional)
    pending$.complete();
  });

  it('submit(): success -> navigate to /movies and stop loading (AAA)', async () => {
    // Arrange
    authSpy.login.mockReturnValue(of({ token: 'x' }));
    component.email = 'admin@demo.com';
    component.password = 'admin123';

    // Act
    component.submit();
    await fixture.whenStable();

    // Assert
    expect(component.loading).toBe(false);
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/movies']);
  });

  it('submit(): error -> show backend message and stop loading (AAA)', async () => {
    // Arrange
    authSpy.login.mockReturnValue(
      throwError(() => ({ error: { message: 'Invalid credentials' } })),
    );
    component.email = 'wrong@demo.com';
    component.password = 'wrong';

    // Act
    component.submit();
    await fixture.whenStable();

    // Assert
    expect(component.loading).toBe(false);
    expect(component.error).toBe('Invalid credentials');
    expect(routerSpy.navigate).not.toHaveBeenCalled();
  });

  it('submit(): error -> fallback to "Login failed" if backend message missing (AAA)', async () => {
    // Arrange
    authSpy.login.mockReturnValue(throwError(() => ({})));
    component.email = 'wrong@demo.com';
    component.password = 'wrong';

    // Act
    component.submit();
    await fixture.whenStable();

    // Assert
    expect(component.loading).toBe(false);
    expect(component.error).toBe('Login failed');
  });

  it('template: should disable submit button when form invalid (empty inputs) (AAA)', () => {
    // Arrange: initial values are empty, template uses required/minlength validators
    fixture.detectChanges();

    // Act: none
    // Assert
    expect(getSubmitBtn().disabled).toBe(true);
  });

  it('template: should enable submit button when form becomes valid (AAA)', async () => {
    // Arrange
    const emailInput = fixture.debugElement.query(By.css('#email'))
      .nativeElement as HTMLInputElement;
    const passInput = fixture.debugElement.query(By.css('#password'))
      .nativeElement as HTMLInputElement;

    // Act: simulate user typing (ngModel updates)
    emailInput.value = 'admin@demo.com';
    emailInput.dispatchEvent(new Event('input'));

    passInput.value = 'admin123';
    passInput.dispatchEvent(new Event('input'));

    fixture.detectChanges();
    await fixture.whenStable();

    // Assert
    expect(getSubmitBtn().disabled).toBe(false);
  });
});
