from django.urls import path
import views as v
urlpatterns = [
 path('',v.home), path('login/<str:role>/',v.login), path('register/',v.register),
 path('logout/',v.logout), path('admin/',v.admin), path('student/',v.student),
 path('admin/exam/<str:eid>/',v.edit_exam), path('student/exam/<str:eid>/',v.exam),
 path('health/',v.health), path('account/password/',v.change_password),
]
