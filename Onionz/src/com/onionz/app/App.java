// SPDX-License-Identifier: GPL-3.0-only
// Onionz – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package com.onionz.app;
import android.app.Application;
public class App extends Application {
 public static App app;public Store store;public Crawler crawler;public volatile String fatal="";
 @Override public void onCreate(){super.onCreate();app=this;Str.init(this);try{store=new Store(this);crawler=new Crawler(this,store);}catch(Throwable e){
  String detail=e.getMessage();if(detail==null)detail=Str.t(R.string.no_details);
  detail=detail.replaceAll("/data/[^\\s,;]+","[private app storage]");
  if(detail.length()>500)detail=detail.substring(0,500);
  fatal=Str.f(R.string.fatal,Str.known(Store.startupStage),e.getClass().getSimpleName(),detail);
 }}
}
