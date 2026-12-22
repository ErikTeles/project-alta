import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  DepartmentSummary,
  JobPositionSummary,
  MandatoryTraining,
  MandatoryTrainingPayload,
  TrainingMatrixAlert,
  TrainingMatrixDashboard,
  TrainingMatrixEntry,
  TrainingMatrixFilters,
  TrainingSummary,
} from '../models/training-matrix.models';

@Injectable({ providedIn: 'root' })
export class TrainingMatrixService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl;
  private readonly options = { withCredentials: true };

  getMatrix(filters: TrainingMatrixFilters): Observable<TrainingMatrixEntry[]> {
    return this.http.get<TrainingMatrixEntry[]>(`${this.baseUrl}/training-matrix`, {
      ...this.options,
      params: this.toParams(filters),
    });
  }

  getDashboard(filters: TrainingMatrixFilters): Observable<TrainingMatrixDashboard> {
    return this.http.get<TrainingMatrixDashboard>(`${this.baseUrl}/training-matrix/dashboard`, {
      ...this.options,
      params: this.toParams(filters),
    });
  }

  getAlerts(filters: TrainingMatrixFilters): Observable<TrainingMatrixAlert[]> {
    return this.http.get<TrainingMatrixAlert[]>(`${this.baseUrl}/training-matrix/alerts`, {
      ...this.options,
      params: this.toParams(filters),
    });
  }

  getMandatoryTrainings(): Observable<MandatoryTraining[]> {
    return this.http.get<MandatoryTraining[]>(`${this.baseUrl}/mandatory-trainings`, this.options);
  }

  createMandatoryTraining(payload: MandatoryTrainingPayload): Observable<MandatoryTraining> {
    return this.http.post<MandatoryTraining>(
      `${this.baseUrl}/mandatory-trainings`,
      payload,
      this.options,
    );
  }

  getTrainings(): Observable<TrainingSummary[]> {
    return this.http.get<TrainingSummary[]>(`${this.baseUrl}/trainings`, this.options);
  }

  getDepartments(): Observable<DepartmentSummary[]> {
    return this.http.get<DepartmentSummary[]>(`${this.baseUrl}/departments`, this.options);
  }

  getJobPositions(): Observable<JobPositionSummary[]> {
    return this.http.get<JobPositionSummary[]>(`${this.baseUrl}/job-positions`, this.options);
  }

  private toParams(filters: TrainingMatrixFilters): HttpParams {
    let params = new HttpParams();

    Object.entries(filters).forEach(([key, value]) => {
      if (value !== null && value !== undefined && value !== '') {
        params = params.set(key, String(value));
      }
    });

    return params;
  }
}
