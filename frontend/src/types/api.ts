export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageResponse<T> {
  items: T[]
  page: number
  size: number
  total: number
}

export interface AuthUser {
  id: number
  name: string
  role: 'COACH' | 'ADMIN' | 'MEMBER'
  phone: string
}

export interface LoginResponse {
  token: string
  expiresIn: number
  user: AuthUser
}

export interface MemberItem {
  id: number
  userId?: number | null
  name: string
  phone: string
  level: string
  latestMeasurementDate?: string
  status: 'NORMAL' | 'PENDING' | 'ALERT'
}

export interface MemberDetail {
  id: number
  userId?: number | null
  coachId?: number | null
  name: string
  phone: string
  gender: 'MALE' | 'FEMALE'
  birthday: string
  level: string
  source: string
  goal?: string
  targetBodyFat?: number
  height?: number
}

export interface MeasurementItem {
  id: number
  memberId: number
  memberName: string
  createdById?: number | null
  date: string
  weight: number
  bodyFat: number
  muscleMass: number
  bmi?: number
  waistline?: number
}

export interface PlanActionItem {
  id: number
  planId: number
  exercise: string
  sets: number
  reps: number
  intensity?: string
  note?: string
}

export interface PlanItem {
  id: number
  memberId: number
  memberName: string
  coachId: number
  coachName: string
  title: string
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'ARCHIVED'
  progressWeek: number
  totalWeeks: number
  referenceMeasurementDate?: string
  referenceWeight?: number
  referenceBodyFat?: number
  referenceMuscleMass?: number
  items?: PlanActionItem[]
}

export interface ReportOverview {
  newMembers: number
  pendingMeasurements: number
  trainingCompletionRate: number
  alerts: number
}

export interface TrendSeries {
  labels: string[]
  series: number[]
}

export interface CompareSeriesItem {
  name: string
  data: number[]
}

export interface CompareReport {
  labels: string[]
  series: CompareSeriesItem[]
}

export interface DashboardMetric {
  key: string
  label: string
  value: string
  hint: string
  delta?: string
  tone: 'primary' | 'success' | 'warning' | 'danger'
}

export interface DashboardAction {
  title: string
  description: string
  to: string
  tone: 'primary' | 'success' | 'warning' | 'neutral'
}

export interface DashboardTodo {
  id: string
  title: string
  description: string
  dueLabel: string
  status: 'urgent' | 'today' | 'upcoming'
  to: string
}

export interface DashboardInsight {
  title: string
  value: string
  description: string
  delta?: string
  tone: 'primary' | 'success' | 'warning'
}

export interface DashboardMemberSpotlight {
  memberId: number
  memberName: string
  stage: string
  tag: string
  trendSummary: string
  nextAction: string
  lastMeasurementDate?: string
  planStatus?: string
}

export interface DashboardFeedItem {
  title: string
  detail: string
  time: string
  type: 'measurement' | 'plan' | 'member' | 'alert'
}

export interface DashboardWorkspace {
  role: AuthUser['role']
  headline: string
  subheadline: string
  metrics: DashboardMetric[]
  quickActions: DashboardAction[]
  todos: DashboardTodo[]
  insights: DashboardInsight[]
  memberSpotlights: DashboardMemberSpotlight[]
  feed: DashboardFeedItem[]
  bodyFatTrend: TrendSeries
  weightTrend: TrendSeries
  planCompletionTrend: TrendSeries
}
