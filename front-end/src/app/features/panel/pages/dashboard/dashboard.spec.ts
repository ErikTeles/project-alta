import { signal } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AuthService } from '../../../../core/auth/auth-service';
import { AttendanceService } from '../../services/attendance-service';
import { EmployeesService } from '../../services/employees-service';
import { TrainingSessionsService } from '../../services/training-sessions-service';

import { Dashboard } from './dashboard';

describe('Dashboard', () => {
  let component: Dashboard;
  let fixture: ComponentFixture<Dashboard>;

  beforeEach(async () => {
    const user = signal({
      id: 'user-1',
      name: 'Maria Silva',
      email: 'maria@alta.com',
      role: 'ADMIN',
    });

    await TestBed.configureTestingModule({
      imports: [Dashboard],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: { authenticatedUser: user.asReadonly() },
        },
        {
          provide: TrainingSessionsService,
          useValue: { listByPeriod: () => of([]) },
        },
        {
          provide: AttendanceService,
          useValue: {
            summary: () =>
              of({
                rate: null,
                present: 0,
                absent: 0,
                total: 0,
                previousRate: null,
                byDepartment: [],
              }),
          },
        },
        {
          provide: EmployeesService,
          useValue: {
            list: () =>
              of({
                content: [],
                page: { size: 0, totalElements: 0, totalPages: 0, number: 0 },
              }),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Dashboard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
