import { ComponentFixture, TestBed } from '@angular/core/testing';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { RegisterComponent } from './register';
import { AuthService } from '../../services/auth.service';

describe('RegisterComponent', () => {
  let component: RegisterComponent;
  let fixture: ComponentFixture<RegisterComponent>;
  let router: Router;

  let authServiceSpy: {
    register: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    authServiceSpy = {
      register: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [RegisterComponent, CommonModule, FormsModule],
      providers: [{ provide: AuthService, useValue: authServiceSpy }, provideRouter([])],
    }).compileComponents();

    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
    vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  function fillValidForm(): void {
    component.firstName = 'John';
    component.lastName = 'Doe';
    component.address = '23 King Fahd Road';
    component.email = 'john.doe@test.com';
    component.password = 'pass123';

    /*
     * Current component requires at least 20 digits.
     */
    component.creditCardId = '12345678901011121314';

    component.creditCardFirstName = 'John';
    component.creditCardLastName = 'Doe';
    component.creditCardExpiration = '2028-12-31';
  }

  it('should create register component', () => {
    expect(component).toBeTruthy();
  });

  it('should show field errors when required fields are empty', () => {
    component.register();

    expect(component.firstNameError).toBe('First name is required.');
    expect(component.lastNameError).toBe('Last name is required.');
    expect(component.addressError).toBe('Address is required.');
    expect(component.emailError).toBe('Email is required.');
    expect(component.passwordError).toBe('Password is required.');
    expect(component.creditCardIdError).toBe('Credit card number is required.');
    expect(component.creditCardFirstNameError).toBe('Card first name is required.');
    expect(component.creditCardLastNameError).toBe('Card last name is required.');
    expect(component.creditCardExpirationError).toBe('Expiration date is required.');

    expect(component.error).toBe('');
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });

  it('should show email format error when email is invalid', () => {
    fillValidForm();
    component.email = 'wrong-email';

    component.register();

    expect(component.emailError).toBe('Enter a valid email address.');
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });

  it('should show credit card number error when card contains letters', () => {
    fillValidForm();
    component.creditCardId = 'CC123456789';

    component.register();

    expect(component.creditCardIdError).toBe('Credit card number must contain digits only.');
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });

  it('should show credit card number error when card is too short', () => {
    fillValidForm();
    component.creditCardId = '12345';

    component.register();

    expect(component.creditCardIdError).toBe('Credit card number must be  20 digits.');
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });

  it('should call register service with valid form data', () => {
    authServiceSpy.register.mockReturnValue(of({ email: 'john.doe@test.com', role: 'USER' }));

    fillValidForm();

    component.register();

    expect(authServiceSpy.register).toHaveBeenCalledWith({
      firstName: 'John',
      lastName: 'Doe',
      address: '23 King Fahd Road',
      email: 'john.doe@test.com',
      password: 'pass123',
      creditCardId: '12345678901011121314',
      creditCardFirstName: 'John',
      creditCardLastName: 'Doe',
      creditCardExpiration: '2028-12-31',
    });

    expect(window.alert).toHaveBeenCalledWith('Account created successfully. Please login.');
    expect(router.navigate).toHaveBeenCalledWith(['/login']);
    expect(component.loading).toBe(false);
  });

  it('should trim text fields before sending request', () => {
    authServiceSpy.register.mockReturnValue(of({ email: 'john.doe@test.com', role: 'USER' }));

    component.firstName = '  John  ';
    component.lastName = '  Doe  ';
    component.address = '  Riyadh  ';
    component.email = '  john.doe@test.com  ';
    component.password = 'pass123';
    component.creditCardId = '  12345678901011121314  ';
    component.creditCardFirstName = '  John  ';
    component.creditCardLastName = '  Doe  ';
    component.creditCardExpiration = '2028-12-31';

    component.register();

    expect(authServiceSpy.register).toHaveBeenCalledWith({
      firstName: 'John',
      lastName: 'Doe',
      address: 'Riyadh',
      email: 'john.doe@test.com',
      password: 'pass123',
      creditCardId: '12345678901011121314',
      creditCardFirstName: 'John',
      creditCardLastName: 'Doe',
      creditCardExpiration: '2028-12-31',
    });
  });

  it('should show backend email error under email field when registration fails', () => {
    authServiceSpy.register.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Email already exists',
        },
      })),
    );

    fillValidForm();

    component.register();
    fixture.detectChanges();

    expect(component.emailError).toBe('Email already exists');
    expect(component.error).toBe('');
    expect(component.loading).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('should show default general error when backend does not return message', () => {
    authServiceSpy.register.mockReturnValue(throwError(() => ({})));

    fillValidForm();

    component.register();
    fixture.detectChanges();

    expect(component.error).toBe('Registration failed.');
    expect(component.loading).toBe(false);
  });
});
