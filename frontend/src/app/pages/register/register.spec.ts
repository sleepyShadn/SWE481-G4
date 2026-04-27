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

    fixture = TestBed.createComponent(RegisterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should create register component', () => {
    expect(component).toBeTruthy();
  });

  it('should show error when required fields are empty', () => {
    component.register();

    expect(component.error).toBe('Please fill in all required fields.');
    expect(authServiceSpy.register).not.toHaveBeenCalled();
  });

  it('should call register service with valid form data', () => {
    authServiceSpy.register.mockReturnValue(of({ email: 'john.doe@test.com', role: 'USER' }));

    vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    component.firstName = 'John';
    component.lastName = 'Doe';
    component.address = '23 King Fahd Road';
    component.email = 'john.doe@test.com';
    component.password = 'pass123';
    component.creditCardId = 'CC123456789';
    component.creditCardFirstName = 'John';
    component.creditCardLastName = 'Doe';
    component.creditCardExpiration = '2028-12-31';

    component.register();

    expect(authServiceSpy.register).toHaveBeenCalledWith({
      firstName: 'John',
      lastName: 'Doe',
      address: '23 King Fahd Road',
      email: 'john.doe@test.com',
      password: 'pass123',
      creditCardId: 'CC123456789',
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

    vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    component.firstName = '  John  ';
    component.lastName = '  Doe  ';
    component.address = '  Riyadh  ';
    component.email = '  john.doe@test.com  ';
    component.password = 'pass123';
    component.creditCardId = '  CC123456789  ';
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
      creditCardId: 'CC123456789',
      creditCardFirstName: 'John',
      creditCardLastName: 'Doe',
      creditCardExpiration: '2028-12-31',
    });
  });

  it('should show backend error message when registration fails', () => {
    authServiceSpy.register.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Email already exists',
        },
      })),
    );

    component.firstName = 'John';
    component.lastName = 'Doe';
    component.address = '23 King Fahd Road';
    component.email = 'john.doe@test.com';
    component.password = 'pass123';
    component.creditCardId = 'CC123456789';
    component.creditCardFirstName = 'John';
    component.creditCardLastName = 'Doe';
    component.creditCardExpiration = '2028-12-31';

    component.register();

    expect(component.error).toBe('Email already exists');
    expect(component.loading).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('should show default error message when backend does not return message', () => {
    authServiceSpy.register.mockReturnValue(throwError(() => ({})));

    component.firstName = 'John';
    component.lastName = 'Doe';
    component.address = '23 King Fahd Road';
    component.email = 'john.doe@test.com';
    component.password = 'pass123';
    component.creditCardId = 'CC123456789';
    component.creditCardFirstName = 'John';
    component.creditCardLastName = 'Doe';
    component.creditCardExpiration = '2028-12-31';

    component.register();

    expect(component.error).toBe('Registration failed.');
    expect(component.loading).toBe(false);
  });
});
