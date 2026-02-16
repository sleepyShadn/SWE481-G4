import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SingleStar } from './single-star';

describe('SingleStar', () => {
  let component: SingleStar;
  let fixture: ComponentFixture<SingleStar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SingleStar]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
