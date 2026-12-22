import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { AttendanceService } from '../../services/attendance-service';
import { TrainingSessionsService } from '../../services/training-sessions-service';

import { Attendance } from './attendance';

describe('Attendance', () => {
  let component: Attendance;
  let fixture: ComponentFixture<Attendance>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Attendance],
      providers: [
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
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Attendance);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
