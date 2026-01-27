/*二次封装uni.request*/
/*import.meta.env.VITE_APP_BASE_API*/
// const baseUrl = 'https://smartold.ruizhihuitech.com/prod-api'
// const baseUrl = 'http://192.168.0.22:8082'
const baseUrl = 'https://192.168.8.2:8088'
// let countClient = 0; //计数器，为多次调用接口准备
const request = (options = {}) =>{
    // countClient++;
    // uni.showLoading({
    //     title: 'loading...',
    //     mask: true
    // }).then(()=>{})

    return new Promise((resolve,reject)=>{
        uni.showLoading({
            title: '加载中',
            mask: true
        });
        uni.request({
            url:baseUrl + options.url || '',
            method: options.method || 'POST',
            data: options.data || {},
            responseType: options.responseType || '',
            dataType: options.dataType || '',
            header: {
                'Content-Type':'application/json; charset=utf-8',
                'Authorization':uni.getStorageSync('token') ? 'Bearer ' + uni.getStorageSync('token') : '',
            },
            success(res) {
                if (res.data.code === 401 || res.data.code === 428) {
                    uni.removeStorageSync("token");
                    resolve(res.data);
                } else if (!uni.getStorageSync('token')) {
                    resolve(res.data);
                } else if (res.data.code === 400 && res.data.msg.includes("注册")) {
                    resolve(res.data);
                } else if(res.data.code === 200 || res.data.code === 500) {
                    if (res.data.data !== null && uni.getStorageSync('token')) {}
                    resolve(res.data)
                } else {
                    // 处理其他状态码
                    resolve(res.data);
                }
            },
            fail(err) {
                reject(err)
            },
            complete() {
                uni.hideLoading();
                // countClient--;
                // if(countClient === 0){
                //     wx.hideLoading()
                // }
            }
        })
    })
}


export default request
