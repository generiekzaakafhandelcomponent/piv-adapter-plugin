/*
 * Copyright 2026 Ritense BV, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from "@angular/core";
import {
  PluginConfigurationComponent,
  PluginConfigurationData,
  PluginManagementService,
  PluginTranslationService
} from "@valtimo/plugin";
import {BehaviorSubject, combineLatest, Observable, Subscription, take, map} from "rxjs";
import {PivAdapterPluginConfig} from "../../models";
import {TranslateService} from "@ngx-translate/core";

@Component({
  standalone: false,
  selector: "valtimo-piv-adapter-plugin-configuration",
  templateUrl: "./configuration.component.html",
})
export class ConfigurationComponent implements PluginConfigurationComponent, OnInit, OnDestroy {
  @Input() save$!: Observable<void>;
  @Input() disabled$!: Observable<boolean>;
  @Input() pluginId!: string;
  @Input() prefillConfiguration$!: Observable<PivAdapterPluginConfig>;
  @Output() valid: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() configuration: EventEmitter<PluginConfigurationData> = new EventEmitter<PluginConfigurationData>();

  private saveSubscription!: Subscription;
  private readonly formValue$ = new BehaviorSubject<PivAdapterPluginConfig | null>(null);
  private readonly valid$ = new BehaviorSubject<boolean>(false);

  authenticationEnabledItems$!: Observable<Array<{ id: string; text: string }>>;

  readonly mTlsSllContextConfigurationItems$: Observable<Array<{ id: string; text: string }>> =
    combineLatest([
      this.pluginManagementService.getPluginConfigurationsByCategory('mtls-sslcontext-plugin'),
      this.translateService.stream('key'),
    ]).pipe(
      map(([configurations]) =>
        configurations.map(configuration => ({
          id: configuration.id,
          text: `[${this.pluginTranslationService.instant('title', configuration.pluginDefinition.key)}] ${configuration.title}`,
        }))
      )
    );

  constructor(
    private readonly pluginManagementService: PluginManagementService,
    private readonly translateService: TranslateService,
    private readonly pluginTranslationService: PluginTranslationService
  ) {}

  ngOnInit(): void {
    this.authenticationEnabledItems$ = combineLatest([
      this.pluginTranslationService.translate("authenticationEnabledJa", this.pluginId),
      this.pluginTranslationService.translate("authenticationEnabledNee", this.pluginId),
    ]).pipe(
      map(([ja, nee]) => [
        {id: "true", text: ja},
        {id: "false", text: nee},
      ])
    );
    this.openSaveSubscription();
  }

  ngOnDestroy() {
    this.saveSubscription?.unsubscribe();
  }

  formValueChange(formValue: PivAdapterPluginConfig): void {
    this.formValue$.next(formValue);
    this.handleValid(formValue);
  }

  private handleValid(formValue: PivAdapterPluginConfig): void {
    const valid = !!(
      formValue.configurationTitle &&
      (formValue.authenticationEnabled !== "true" || formValue.mTlsSslContextConfiguration) &&
      formValue.pivAdapterBaseUrl &&
      formValue.tokenBaseUrl &&
      formValue.tenantUuid &&
      formValue.tokenClientId &&
      formValue.tokenSecret &&
      formValue.hipName
    );
    this.valid$.next(valid);
    this.valid.emit(valid);
  }

  private openSaveSubscription(): void {
    this.saveSubscription = this.save$?.subscribe(() => {
      combineLatest([this.formValue$, this.valid$])
        .pipe(take(1))
        .subscribe(([formValue, valid]) => {
          if (valid) {
            this.configuration.emit(formValue!);
          }
        });
    });
  }
}
