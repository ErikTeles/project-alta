import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../core/auth/auth.service';
import { SignIn } from './sign-in';

describe('SignIn', () => {
  let component: SignIn;
  let fixture: ComponentFixture<SignIn>;
  let login: ReturnType<typeof vi.fn>;
  let navigate: ReturnType<typeof vi.spyOn>;

  const element = () => fixture.nativeElement as HTMLElement;

  async function fillAndSubmit(email: string, password: string) {
    const emailInput = element().querySelector<HTMLInputElement>('#email')!;
    const passwordInput = element().querySelector<HTMLInputElement>('#password')!;

    emailInput.value = email;
    emailInput.dispatchEvent(new Event('input'));
    passwordInput.value = password;
    passwordInput.dispatchEvent(new Event('input'));

    element().querySelector('form')!.dispatchEvent(new Event('submit'));
    await fixture.whenStable();
  }

  beforeEach(async () => {
    login = vi.fn();

    await TestBed.configureTestingModule({
      imports: [SignIn],
      providers: [provideRouter([]), { provide: AuthService, useValue: { login } }],
    }).compileComponents();

    navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    fixture = TestBed.createComponent(SignIn);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('does not call the API and shows errors when the form is empty', async () => {
    await fillAndSubmit('', '');

    expect(login).not.toHaveBeenCalled();
    expect(element().textContent).toContain('O e-mail é obrigatório.');
    expect(element().textContent).toContain('A senha é obrigatória.');
  });

  it('rejects an invalid e-mail', async () => {
    await fillAndSubmit('abc', 'x');

    expect(login).not.toHaveBeenCalled();
    expect(element().textContent).toContain('O e-mail deve ser válido.');
  });

  it('sends the credentials and goes to the dashboard on success', async () => {
    login.mockReturnValue(of(undefined));

    await fillAndSubmit(' admin@alta.local ', 'admin12345');

    expect(login).toHaveBeenCalledWith({
      email: 'admin@alta.local',
      password: 'admin12345',
      rememberMe: false,
    });
    expect(navigate).toHaveBeenCalledWith(['/painel/dashboard']);
  });

  it('shows a friendly message when the API answers 401', async () => {
    login.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 401 })));

    await fillAndSubmit('admin@alta.local', 'errada');

    expect(element().querySelector('[role="alert"]')?.textContent).toContain(
      'E-mail ou senha incorretos.',
    );
    expect(navigate).not.toHaveBeenCalled();
  });

  it('shows the connection message when the proxy cannot reach the API (504)', async () => {
    login.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 504 })));

    await fillAndSubmit('admin@alta.local', 'admin12345');

    expect(element().querySelector('[role="alert"]')?.textContent).toContain(
      'Não foi possível conectar ao servidor',
    );
  });

  it('shows a connection message when the API is offline', async () => {
    login.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));

    await fillAndSubmit('admin@alta.local', 'admin12345');

    expect(element().querySelector('[role="alert"]')?.textContent).toContain(
      'Não foi possível conectar ao servidor',
    );
  });
});
