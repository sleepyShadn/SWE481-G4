import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, ActivatedRoute, convertToParamMap } from '@angular/router';
import { of } from 'rxjs';

import { SingleStar } from './single-star';

describe('SingleStar', () => {
  let component: SingleStar;
  let fixture: ComponentFixture<SingleStar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SingleStar],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            params: of({ id: 'nm0000001' }),
            snapshot: {
              paramMap: convertToParamMap({ id: 'nm0000001' }),
            },
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});