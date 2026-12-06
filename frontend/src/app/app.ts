import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { timeout } from 'rxjs';
import { environment } from './environment';
import { HttpRefresh } from './http-refresh';

type Role = 'CUSTOMER' | 'ADMIN' | 'DELIVERY_STAFF';
interface User { id:number; email:string; role:Role; status:string; contactName:string; phone:string; customerId:number|null; shopName:string|null; requestedShopName:string|null; requestedAddress:string|null; requestedCity:string|null; requestedPostalCode:string|null; }
interface Product { id:number; productCode:string; name:string; description:string|null; packetDescription:string; pricePerPacket:number; currency:string; active:boolean; }
interface Line { id:number; productId:number; productCode:string; productName:string; packetDescription:string; quantity:number; deliveredQuantity:number; cancelledQuantity:number; remainingQuantity:number; unitPrice:number; lineTotal:number; }
interface Order { id:number; orderNumber:string; customerId:number; shopName:string; contactName:string; phone:string; addressLine1:string; addressLine2:string|null; city:string; postalCode:string; placedAt:string; expectedDeliveryDate:string; status:string; subtotal:number; totalAmount:number; currency:string; items:Line[]; }
interface Staff { id:number; userId:number; email:string; contactName:string; phone:string; }
interface Shop { id:number; shopName:string; contactName:string; phone:string; addressLine1:string; addressLine2:string|null; city:string; postalCode:string; }
interface Delivery { id:number; orderId:number; orderNumber:string; staffId:number; staffName:string; status:string; expectedDeliveryDate:string; shopName:string; contactName:string; phone:string; address:string; city:string; postalCode:string; items:Line[]; }
interface Settings { cutoffTime:string; timeZone:string; nonDeliveryWeekdays:number[]; nonDeliveryDates:{id:number;date:string;reason:string}[]; }
interface OrderingInfo { cutoffTime:string; timeZone:string; open:boolean; nextDeliveryDate:string; message:string; }
interface Account { id:number; email:string; role:Role; status:string; contactName:string; shopName:string|null; }
interface Payment { id:number; amount:number; method:string; status:string; referenceNumber:string|null; collectedAt:string; collectedBy:string; }

@Component({ selector:'app-root', standalone:true, imports:[FormsModule,CommonModule], templateUrl:'./app.html', styleUrl:'./app.scss' })
export class App implements OnInit {
  readonly Object=Object; readonly sum=(a:number,b:number)=>a+b; readonly active=(p:Product)=>p.active;
  readonly api = environment.apiUrl;
  user:User|null=null; loading=false; loginLoading=false; registrationLoading=false; message=''; error=''; view='home';
  email=''; password=''; registration:any={email:'',password:'',contactName:'',phone:'',shopName:'',addressLine1:'',addressLine2:'',city:'',postalCode:''};
  products:Product[]=[]; cart:Record<number,number>={}; orders:Order[]=[]; pending:User[]=[]; staff:Staff[]=[]; shops:Shop[]=[]; registrationShop:Record<number,number|null>={}; deliveries:Delivery[]=[]; settings:Settings|null=null; ordering:OrderingInfo|null=null;
  productForm:any={productCode:'',name:'',description:'',packetDescription:'',pricePerPacket:0,active:true}; editingProduct:number|null=null;
  staffForm:any={email:'',password:'',contactName:'',phone:''}; closedDate=''; weekday=7; paymentFor:Record<number,any>={}; paymentData:any={amount:0,method:'CASH',referenceNumber:'',notes:''}; 
  editingShop:number|null=null; shopForm:any={shopName:'',contactName:'',phone:'',addressLine1:'',addressLine2:'',city:'',postalCode:''};
  passwordForm={currentPassword:'',newPassword:'',confirmPassword:''}; accounts:Account[]=[]; resetResult:{email:string;temporaryPassword:string}|null=null;
  // Zoneless + OnPush (Angular 22 default): re-render after every HTTP call completes. See http-refresh.ts.
  constructor(private http:HttpClient, private cdr:ChangeDetectorRef, refresh:HttpRefresh){refresh.completed.subscribe(()=>cdr.markForCheck());}
  paymentsByOrder:Record<number,Payment[]>={};
  readonly mobilePattern=/^\d{10}$/;
  ngOnInit(){this.loadOrdering();const token=sessionStorage.getItem('chapathi_token');if(token)this.http.get<User>(`${this.api}/auth/me`).subscribe({next:u=>{this.user=u;this.loadDashboard();},error:()=>this.logout(false)});}
  private call<T>(method:string,path:string,body?:unknown,ok?:(value:T)=>void,form?:'login'|'registration'){this.loading=true;if(form==='login')this.loginLoading=true;if(form==='registration')this.registrationLoading=true;this.error='';this.message='';const finish=()=>{this.loading=false;if(form==='login')this.loginLoading=false;if(form==='registration')this.registrationLoading=false;};this.http.request<T>(method,`${this.api}${path}`,body===undefined?{}:{body}).pipe(timeout(30000)).subscribe({next:v=>{finish();ok?.(v);},error:e=>{finish();this.error=e?.name==='TimeoutError'?'The server took too long to respond. Check that the backend and database are running, then try again.':e?.error?.message||'The request could not be completed.';}});}
  login(){this.call<any>('POST','/auth/login',{email:this.email,password:this.password},r=>{sessionStorage.setItem('chapathi_token',r.token);this.http.get<User>(`${this.api}/auth/me`).subscribe({next:u=>{this.user=u;this.message='Welcome back.';this.loadDashboard();},error:()=>this.logout(false)});},'login');}
  register(){this.registration.phone=(this.registration.phone||'').replace(/\s+/g,'');if(!this.mobilePattern.test(this.registration.phone)){this.error='Enter a valid 10-digit mobile number.';return;}this.call<any>('POST','/auth/register',this.registration,()=>{this.message='Registration received. An administrator must approve your account before you can sign in.';this.registration={email:'',password:'',contactName:'',phone:'',shopName:'',addressLine1:'',addressLine2:'',city:'',postalCode:''};},'registration');}
  logout(show=true){sessionStorage.removeItem('chapathi_token');this.user=null;this.orders=[];this.accounts=[];this.resetResult=null;this.passwordForm={currentPassword:'',newPassword:'',confirmPassword:''};this.deliveries=[];this.view='home';if(show)this.message='You have been signed out.';}
  loadOrdering(){this.http.get<OrderingInfo>(`${this.api}/ordering-info`).subscribe({next:v=>this.ordering=v,error:()=>this.ordering=null});}
  loadDashboard(){if(!this.user)return;this.loadOrdering();this.loadProducts();if(this.user.role==='CUSTOMER')this.loadOrders();if(this.user.role==='ADMIN'){this.loadOrders(true);this.loadPending();this.loadStaff();this.loadAccounts();this.loadSettings();this.http.get<Shop[]>(`${this.api}/admin/users/shops`).subscribe({next:v=>this.shops=v});this.http.get<Delivery[]>(`${this.api}/admin/deliveries`).subscribe({next:v=>this.deliveries=v});}if(this.user.role==='DELIVERY_STAFF')this.loadDeliveries();}
  loadProducts(){this.http.get<Product[]>(`${this.api}/products${this.user?.role==='ADMIN'?'/admin':''}`).subscribe({next:v=>this.products=v,error:e=>this.error=e?.error?.message||'Could not load products'});}
  loadOrders(admin=false){this.http.get<Order[]>(`${this.api}/${admin?'admin/':''}orders`).subscribe({next:v=>this.orders=v,error:e=>this.error=e?.error?.message||'Could not load orders'});}
  loadPending(){this.http.get<User[]>(`${this.api}/admin/users/pending`).subscribe({next:v=>this.pending=v,error:e=>this.error=e?.error?.message||'Could not load registrations'});}
  loadStaff(){this.http.get<Staff[]>(`${this.api}/admin/users/delivery-staff`).subscribe({next:v=>this.staff=v,error:e=>this.error=e?.error?.message||'Could not load delivery staff'});}
  loadDeliveries(){this.http.get<Delivery[]>(`${this.api}/delivery/assignments`).subscribe({next:v=>this.deliveries=v,error:e=>this.error=e?.error?.message||'Could not load assignments'});}
  loadSettings(){this.http.get<Settings>(`${this.api}/admin/settings`).subscribe({next:v=>this.settings=v,error:e=>this.error=e?.error?.message||'Could not load business settings'});}
  setView(v:string){this.view=v;this.error='';this.message='';this.resetResult=null;}
  changePassword(){const f=this.passwordForm;const min=this.user?.role==='ADMIN'?12:10;if(!f.currentPassword){this.error='Enter your current password.';return;}if(f.newPassword.length<min){this.error=`The new password must be at least ${min} characters.`;return;}if(f.newPassword!==f.confirmPassword){this.error='The new passwords do not match.';return;}this.call<{message:string}>('POST','/auth/change-password',{currentPassword:f.currentPassword,newPassword:f.newPassword},r=>{this.passwordForm={currentPassword:'',newPassword:'',confirmPassword:''};this.message=r.message;});}
  loadAccounts(){this.http.get<Account[]>(`${this.api}/admin/users/accounts`).subscribe({next:v=>this.accounts=v,error:e=>this.error=e?.error?.message||'Could not load accounts'});}
  resetPassword(a:Account){if(!confirm(`Reset the password for ${a.email}? Their current password will stop working.`))return;this.resetResult=null;this.call<any>('POST',`/admin/users/${a.id}/reset-password`,undefined,r=>{this.resetResult={email:r.email,temporaryPassword:r.temporaryPassword};this.message=r.message;});}
  quantity(id:number){return this.cart[id]||0;}
  changeQty(p:Product,qty:number){if(qty<=0)delete this.cart[p.id];else this.cart[p.id]=Math.floor(qty);}
  cartTotal(){return this.products.filter(p=>this.cart[p.id]>0).reduce((sum,p)=>sum+p.pricePerPacket*this.cart[p.id],0);}
  placeOrder(){const items=Object.entries(this.cart).map(([productId,quantity])=>({productId:Number(productId),quantity}));if(!items.length){this.error='Choose at least one product.';return;}this.call<Order>('POST','/orders',{items},o=>{this.message=`Order ${o.orderNumber} was placed.`;this.cart={};this.loadOrders();this.view='orders';});}
  customerCancel(o:Order){if(!confirm(`Cancel order ${o.orderNumber}? This cannot be undone.`))return;this.call<Order>('POST',`/orders/${o.id}/cancel`,{},()=>{this.message='Order cancelled.';this.loadOrders();});}
  cancelRemainder(o:Order){if(!confirm(`Cancel the remaining undelivered packets for order ${o.orderNumber}? This cannot be undone.`))return;this.call<Order>('POST',`/orders/${o.id}/cancel-remainder`,{},()=>{this.message='The remaining quantities were cancelled.';this.loadOrders();});}
  saveProduct(){const method=this.editingProduct?'PUT':'POST';const path=this.editingProduct?`/products/${this.editingProduct}`:'/products';this.call<Product>(method,path,this.productForm,()=>{this.productForm={productCode:'',name:'',description:'',packetDescription:'',pricePerPacket:0,active:true};this.editingProduct=null;this.message='Product saved.';this.loadProducts();});}
  editProduct(p:Product){this.editingProduct=p.id;this.productForm={...p};this.setView('products');}
  deactivate(p:Product){this.call<void>('DELETE',`/products/${p.id}`,undefined,()=>{this.message='Product deactivated.';this.loadProducts();});}
  approve(u:User,existingCustomerId:number|null=null){const chosen=existingCustomerId??this.registrationShop[u.id]??null;this.call<User>('POST',`/admin/users/${u.id}/approve`,{existingCustomerId:chosen},()=>{this.message='Customer registration approved and linked to a shop.';this.loadPending();this.loadDashboard();});}
  reject(u:User){this.call<void>('POST',`/admin/users/${u.id}/reject`,{},()=>{this.message='Registration rejected.';this.loadPending();});}
  createStaff(){this.call<Staff>('POST','/admin/users/delivery-staff',this.staffForm,()=>{this.staffForm={email:'',password:'',contactName:'',phone:''};this.message='Delivery staff account created.';this.loadStaff();this.loadAccounts();});}
  editShop(shop:Shop){this.editingShop=shop.id;this.shopForm={...shop};}
  saveShop(){if(this.editingShop===null)return;this.call<Shop>('PUT',`/admin/users/shops/${this.editingShop}`,this.shopForm,()=>{this.message='Shop details updated.';this.editingShop=null;this.loadDashboard();});}
  updateStatus(o:Order,status:string){if(!status)return;if((status==='CANCELLED'||status==='REMAINING_CANCELLED')&&!confirm(status==='CANCELLED'?`Cancel order ${o.orderNumber} for ${o.shopName}? This cannot be undone.`:`Cancel the remaining undelivered packets for order ${o.orderNumber}? This cannot be undone.`))return;this.call<Order>('PATCH',`/admin/orders/${o.id}/status`,{status,note:''},()=>{this.message=`Order ${o.orderNumber} updated.`;this.loadOrders(true);});}
  assign(o:Order,staffId:number){const method=['ASSIGNED','PARTIALLY_DELIVERED','DELIVERY_FAILED'].includes(o.status)?'PUT':'POST';this.call<Delivery>(method,`/admin/orders/${o.id}/delivery`,{deliveryStaffId:staffId},()=>{this.message='Delivery assigned.';this.loadOrders(true);});}
  collectDeliveryPayment(d:Delivery,amount:number,method:string){this.call<any>('POST',`/orders/${d.orderId}/payments`,{amount,method,referenceNumber:'',notes:'Collected during delivery'},()=>{this.message='Payment recorded.';});}
  startDelivery(d:Delivery){this.call<Delivery>('POST',`/delivery/orders/${d.orderId}/start`,{},()=>{this.message='Delivery started.';this.loadDeliveries();});}
  deliveryFor(orderId:number){return this.deliveries.find(d=>d.orderId===orderId);}
  saveSettings(){if(!this.settings)return;this.call<Settings>('PUT','/admin/settings',{cutoffTime:this.settings.cutoffTime,timeZone:this.settings.timeZone},()=>{this.message='Ordering settings saved.';this.loadSettings();this.loadOrdering();});}
  addWeekday(){this.call<Settings>('POST','/admin/settings/closed-weekdays',{isoDayOfWeek:Number(this.weekday),reason:''},()=>{this.message='Non-delivery weekday added.';this.loadSettings();});}
  removeWeekday(day:number){this.call<void>('DELETE',`/admin/settings/closed-weekdays/${day}`,undefined,()=>this.loadSettings());}
  addClosedDate(){if(!this.closedDate)return;this.call<Settings>('POST','/admin/settings/closed-dates',{closedDate:this.closedDate,reason:''},()=>{this.closedDate='';this.message='Non-delivery date added.';this.loadSettings();});}
  removeClosedDate(id:number){this.call<void>('DELETE',`/admin/settings/closed-dates/${id}`,undefined,()=>this.loadSettings());}
  submitAttempt(d:Delivery,result:'DELIVERED'|'PARTIAL'|'FAILED'){const lines=d.items.filter(i=>i.remainingQuantity>0).map(i=>({orderItemId:i.id,quantityDelivered:result==='FAILED'?0:result==='DELIVERED'?i.remainingQuantity:Number((document.getElementById(`qty-${d.id}-${i.id}`) as HTMLInputElement)?.value||0)}));const failureReason=result==='FAILED'?(document.getElementById(`reason-${d.id}`) as HTMLInputElement)?.value:'';this.call<Delivery>('POST',`/delivery/orders/${d.orderId}/attempts`,{result,failureReason,notes:'',items:lines},()=>{this.message='Delivery update recorded.';this.loadDeliveries();});}
  showPayments(o:Order){if(this.paymentFor[o.id]){this.paymentFor[o.id]=false;return;}this.paymentFor[o.id]=true;delete this.paymentsByOrder[o.id];this.loadPayments(o,this.user?.role!=='ADMIN');}
  // Customers see "No payments recorded" briefly; the empty message then hides itself. Admins keep the panel open to record payments.
  loadPayments(o:Order,autoHideWhenEmpty=false){this.http.get<any>(`${this.api}/orders/${o.id}/payments`).subscribe({next:r=>{const list:Payment[]=r.payments||[];this.paymentsByOrder[o.id]=list;if(autoHideWhenEmpty&&!list.length){setTimeout(()=>{if(!this.paymentsByOrder[o.id]?.length){this.paymentFor[o.id]=false;this.cdr.markForCheck();}},4000);}},error:e=>{this.paymentFor[o.id]=false;this.error=e?.error?.message||'Could not load payments';}});}
  collectPayment(o:Order){const data=this.paymentData;this.call<any>('POST',`/orders/${o.id}/payments`,data,()=>{this.paymentData={amount:0,method:'CASH',referenceNumber:'',notes:''};this.loadPayments(o);this.message='Payment recorded.';});}
  rupees(value:number){return new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR'}).format(value||0);}
  weekdayName(day:number){return ['Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday'][day-1]||'Unknown';}
  statuses(current:string){const map:Record<string,string[]>={PLACED:['CONFIRMED','CANCELLED'],CONFIRMED:['PREPARING','CANCELLED'],PREPARING:['READY_FOR_DELIVERY','CANCELLED'],READY_FOR_DELIVERY:['CANCELLED'],ASSIGNED:['CANCELLED'],PARTIALLY_DELIVERED:['REMAINING_CANCELLED'],DELIVERY_FAILED:['REMAINING_CANCELLED']};return map[current]||[];}
}
